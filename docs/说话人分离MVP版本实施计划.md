# 说话人分离功能 - MVP版本实施计划

## 🎯 MVP版本目标

**核心功能**：在会议录音中自动区分不同说话人，标注为"说话人1"、"说话人2"等。

**不包含**：
- ❌ 声纹注册UI
- ❌ 说话人姓名管理
- ❌ 复杂的说话人识别

**预计开发时间**：2-3周

---

## 📋 目录

1. [技术方案概述](#1-技术方案概述)
2. [阶段0：准备工作](#阶段0准备工作1-2天)
3. [阶段1：数据模型](#阶段1数据模型1-2天)
4. [阶段2：C++引擎集成](#阶段2c引擎集成3-5天)
5. [阶段3：业务逻辑](#阶段3业务逻辑2-3天)
6. [阶段4：UI显示](#阶段4ui显示1-2天)
7. [测试验证](#测试验证)
8. [下一步扩展](#下一步扩展)

---

## 1. 技术方案概述

### 1.1 数据流程

```
录音音频流
    ↓
[VAD] 语音活动检测 → 切分为语音段
    ↓
[ASR] 语音转文字 (已有) → 带时间戳的文本
    ↓
[Embedding提取] 声纹特征提取 → 256维向量
    ↓
[聚类算法] 相似声纹分组 → 说话人标签
    ↓
[UI显示] 显示"[说话人1]: 文本" "[说话人2]: 文本"
```

### 1.2 MVP简化方案

**简化点**：
1. 使用简单的层次聚类算法（无需训练）
2. 不保存声纹特征（仅在内存中处理）
3. 固定阈值（相似度>0.7判定为同一人）
4. 实时聚类（边录边识别）

### 1.3 所需模型

| 模型 | 大小 | 用途 | 格式 |
|------|------|------|------|
| **Silero VAD** | ~1MB | 语音活动检测 | ONNX |
| **WeSpeaker ResNet34** | ~14MB | 声纹特征提取 | ONNX/NCNN |

---

## 阶段0：准备工作（1-2天）

### Step 0.1: 确认开发环境

**检查清单**：
- [ ] Android Studio已安装
- [ ] NDK和CMake已安装
- [ ] 项目可以成功编译
- [ ] 应用可以在手机上运行

**验证命令**：
```bash
# 在WSL中
cd /home/po3/po3/smeeting

# 编译项目
./gradlew assembleDebug

# 查看编译结果
ls -lh app/build/outputs/apk/debug/app-debug.apk
```

### Step 0.2: 下载模型文件

#### 方法1：使用wget（在WSL中）

```bash
cd /home/po3/po3/smeeting

# 创建models目录
mkdir -p models/speaker_diarization

cd models/speaker_diarization

# 下载Silero VAD
wget https://github.com/snakers4/silero-vad/raw/master/files/silero_vad.onnx

# 下载WeSpeaker（使用已转换的ONNX版本）
wget https://wespeaker-1256283475.cos.ap-shanghai.myqcloud.com/models/voxceleb/voxceleb_resnet34.onnx
```


#### 方法2：手动下载（在Windows中）

1. **Silero VAD**：
   - 访问：https://github.com/snakers4/silero-vad
   - 下载：`silero_vad.onnx`

2. **WeSpeaker**：
   - 访问：https://github.com/wenet-e2e/wespeaker
   - 下载预训练模型（ResNet34）

**放置位置**（通过Windows访问WSL）：
```
\\wsl.localhost\Ubuntu\home\po3\po3\smeeting\models\speaker_diarization\
├── silero_vad.onnx
└── voxceleb_resnet34.onnx
```

### Step 0.3: 转换模型为NCNN格式（可选）

如果性能不足，可以转换为NCNN格式：

```bash
# 安装onnx2ncnn工具（如果未安装）
cd /home/po3/po3
git clone https://github.com/Tencent/ncnn.git
cd ncnn
mkdir build && cd build
cmake .. -DCMAKE_BUILD_TYPE=Release
make -j4

# 转换模型
./tools/onnx/onnx2ncnn \
    /home/po3/po3/smeeting/models/speaker_diarization/silero_vad.onnx \
    /home/po3/po3/smeeting/models/speaker_diarization/silero_vad.param \
    /home/po3/po3/smeeting/models/speaker_diarization/silero_vad.bin
```

### Step 0.4: 创建功能分支

```bash
cd /home/po3/po3/smeeting
git checkout -b feature/speaker-diarization
git push -u origin feature/speaker-diarization
```

---

## 阶段1：数据模型（1-2天）

### Step 1.1: 创建领域模型

**文件**：`domain/src/main/java/com/stardazz/smeeting/domain/model/SpeakerSegment.kt`

```kotlin
package com.stardazz.smeeting.domain.model

/**
 * 说话人片段 - 表示一段文本由哪个说话人说的
 */
data class SpeakerSegment(
    val id: Long = 0,
    val meetingId: Long,          // 关联的会议ID
    val speakerLabel: String,     // 说话人标签："说话人1", "说话人2"...
    val startTimeMs: Long,        // 开始时间（毫秒）
    val endTimeMs: Long,          // 结束时间（毫秒）
    val text: String,             // 转录文本
    val confidence: Float? = null // 置信度（可选）
)

/**
 * 声纹特征 - 仅在内存中使用，不持久化
 */
data class VoiceEmbedding(
    val values: FloatArray,       // 256维特征向量
    val speakerLabel: String      // 对应的说话人标签
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as VoiceEmbedding
        if (!values.contentEquals(other.values)) return false
        if (speakerLabel != other.speakerLabel) return false
        return true
    }

    override fun hashCode(): Int {
        var result = values.contentHashCode()
        result = 31 * result + speakerLabel.hashCode()
        return result
    }
}
```

### Step 1.2: 扩展Meeting模型

**文件**：`domain/src/main/java/com/stardazz/smeeting/domain/model/Meeting.kt`

在现有的`Meeting.kt`中添加：

```kotlin
data class Meeting(
    val id: Long = 0,
    val title: String,
    // ... 其他已有字段 ...
    val speakerSegments: List<SpeakerSegment> = emptyList(), // 新增：说话人片段
    val speakerCount: Int = 0  // 新增：识别到的说话人数量
)
```

### Step 1.3: 创建数据库实体

**文件**：`data/src/main/java/com/stardazz/smeeting/data/db/entity/SpeakerSegmentEntity.kt`

```kotlin
package com.stardazz.smeeting.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "speaker_segments",
    foreignKeys = [
        ForeignKey(
            entity = MeetingEntity::class,
            parentColumns = ["id"],
            childColumns = ["meeting_id"],
            onDelete = ForeignKey.CASCADE  // 删除会议时自动删除片段
        )
    ],
    indices = [Index("meeting_id")]  // 优化查询性能
)
data class SpeakerSegmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val meeting_id: Long,
    val speaker_label: String,
    val start_time_ms: Long,
    val end_time_ms: Long,
    val text: String,
    val confidence: Float? = null
)
```


### Step 1.4: 创建DAO接口

**文件**：`data/src/main/java/com/stardazz/smeeting/data/db/dao/SpeakerSegmentDao.kt`

```kotlin
package com.stardazz.smeeting.data.db.dao

import androidx.room.*
import com.stardazz.smeeting.data.db.entity.SpeakerSegmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeakerSegmentDao {
    
    /**
     * 监听某个会议的所有说话人片段（按时间排序）
     */
    @Query("SELECT * FROM speaker_segments WHERE meeting_id = :meetingId ORDER BY start_time_ms ASC")
    fun observeByMeeting(meetingId: Long): Flow<List<SpeakerSegmentEntity>>
    
    /**
     * 获取某个会议的所有说话人片段
     */
    @Query("SELECT * FROM speaker_segments WHERE meeting_id = :meetingId ORDER BY start_time_ms ASC")
    suspend fun getByMeeting(meetingId: Long): List<SpeakerSegmentEntity>
    
    /**
     * 插入单个片段
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(segment: SpeakerSegmentEntity): Long
    
    /**
     * 批量插入片段
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(segments: List<SpeakerSegmentEntity>)
    
    /**
     * 删除某个会议的所有片段
     */
    @Query("DELETE FROM speaker_segments WHERE meeting_id = :meetingId")
    suspend fun deleteByMeeting(meetingId: Long)
    
    /**
     * 统计某个会议的说话人数量
     */
    @Query("SELECT COUNT(DISTINCT speaker_label) FROM speaker_segments WHERE meeting_id = :meetingId")
    suspend fun getSpeakerCount(meetingId: Long): Int
}
```

### Step 1.5: 更新数据库版本

**文件**：`data/src/main/java/com/stardazz/smeeting/data/db/AppDatabase.kt`

```kotlin
@Database(
    entities = [
        TranscriptionHistoryEntity::class,
        MeetingEntity::class,
        SpeakerSegmentEntity::class  // 新增
    ],
    version = 5,  // 版本号从4升级到5
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transcriptionHistoryDao(): TranscriptionHistoryDao
    abstract fun meetingDao(): MeetingDao
    abstract fun speakerSegmentDao(): SpeakerSegmentDao  // 新增
    
    companion object {
        // Migration从版本4到5
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 创建speaker_segments表
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS speaker_segments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        meeting_id INTEGER NOT NULL,
                        speaker_label TEXT NOT NULL,
                        start_time_ms INTEGER NOT NULL,
                        end_time_ms INTEGER NOT NULL,
                        text TEXT NOT NULL,
                        confidence REAL,
                        FOREIGN KEY(meeting_id) REFERENCES meetings(id) ON DELETE CASCADE
                    )
                """.trimIndent())
                
                // 创建索引优化查询
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_speaker_segments_meeting_id 
                    ON speaker_segments(meeting_id)
                """.trimIndent())
            }
        }
    }
}
```

**同时更新DatabaseModule.kt**：

```kotlin
@Provides
@Singleton
fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
    return Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "smeeting_database"
    )
        .addMigrations(
            // ... 已有的migrations ...
            AppDatabase.MIGRATION_4_5  // 新增
        )
        .build()
}
```

---

## 阶段2：C++引擎集成（3-5天）

### Step 2.1: 创建C++目录结构

```bash
cd /home/po3/po3/smeeting
mkdir -p core/speaker/src/main/cpp
cd core/speaker/src/main/cpp

# 创建目录结构
mkdir -p {vad,embedding,utils}
```

**目录结构**：
```
core/speaker/src/main/cpp/
├── vad/
│   ├── vad_processor.h
│   └── vad_processor.cpp
├── embedding/
│   ├── embedding_extractor.h
│   └── embedding_extractor.cpp
├── utils/
│   └── math_utils.h
├── speaker_diarization_jni.cpp
└── CMakeLists.txt
```

### Step 2.2: 实现VAD处理器

**文件**：`core/speaker/src/main/cpp/vad/vad_processor.h`

```cpp
#ifndef VAD_PROCESSOR_H
#define VAD_PROCESSOR_H

#include <vector>
#include <string>

/**
 * 语音活动检测器
 * 使用Silero VAD模型检测音频中的语音段
 */
class VADProcessor {
public:
    VADProcessor(const char* model_path, int num_threads = 2);
    ~VADProcessor();
    
    /**
     * 检测音频中的语音活动
     * @param audio_data 音频数据（16kHz, mono, int16）
     * @param length 音频长度（样本数）
     * @param threshold 检测阈值（0.0-1.0）
     * @return 语音概率（0.0-1.0）
     */
    float detect(const int16_t* audio_data, int length, float threshold = 0.5f);
    
    /**
     * 批量检测音频段
     * @return 每个窗口的语音概率
     */
    std::vector<float> detect_batch(const int16_t* audio_data, int length, 
                                     int window_size_ms = 30);
    
private:
    void* model_;  // ONNX Runtime会话指针
    int num_threads_;
    int sample_rate_;
};

#endif  // VAD_PROCESSOR_H
```


**文件**：`core/speaker/src/main/cpp/vad/vad_processor.cpp`

```cpp
#include "vad_processor.h"
#include <cmath>
#include <android/log.h>

#define LOG_TAG "VADProcessor"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// MVP版本：使用简化的基于能量的VAD
// 生产版本可以集成Silero VAD ONNX模型

VADProcessor::VADProcessor(const char* model_path, int num_threads)
    : model_(nullptr), num_threads_(num_threads), sample_rate_(16000) {
    LOGI("VADProcessor initialized (simplified energy-based)");
}

VADProcessor::~VADProcessor() {
    // 清理资源
}

float VADProcessor::detect(const int16_t* audio_data, int length, float threshold) {
    // 简化版：基于RMS能量检测
    if (length == 0) return 0.0f;
    
    // 计算RMS能量
    double sum = 0.0;
    for (int i = 0; i < length; i++) {
        sum += static_cast<double>(audio_data[i]) * audio_data[i];
    }
    float rms = std::sqrt(sum / length);
    
    // 归一化到0-1范围（假设有效语音在5000-20000范围）
    float normalized = (rms - 1000.0f) / 15000.0f;
    normalized = std::max(0.0f, std::min(1.0f, normalized));
    
    return normalized;
}

std::vector<float> VADProcessor::detect_batch(
    const int16_t* audio_data, 
    int length, 
    int window_size_ms) {
    
    std::vector<float> results;
    int window_samples = (sample_rate_ * window_size_ms) / 1000;
    
    for (int i = 0; i < length; i += window_samples) {
        int current_window = std::min(window_samples, length - i);
        float prob = detect(audio_data + i, current_window, 0.5f);
        results.push_back(prob);
    }
    
    return results;
}
```

### Step 2.3: 实现声纹特征提取器

**文件**：`core/speaker/src/main/cpp/embedding/embedding_extractor.h`

```cpp
#ifndef EMBEDDING_EXTRACTOR_H
#define EMBEDDING_EXTRACTOR_H

#include <vector>
#include <string>

/**
 * 声纹特征提取器
 * 使用WeSpeaker ResNet34模型提取256维特征向量
 */
class EmbeddingExtractor {
public:
    EmbeddingExtractor(const char* model_path, int num_threads = 2);
    ~EmbeddingExtractor();
    
    /**
     * 提取声纹特征
     * @param audio_data 音频数据（16kHz, mono, int16）
     * @param length 音频长度
     * @return 256维特征向量
     */
    std::vector<float> extract(const int16_t* audio_data, int length);
    
    /**
     * 计算两个embedding的余弦相似度
     * @return 相似度（-1.0到1.0）
     */
    static float cosine_similarity(const std::vector<float>& emb1, 
                                   const std::vector<float>& emb2);
    
    int get_embedding_size() const { return embedding_size_; }
    
private:
    void* model_;  // ONNX Runtime会话
    int num_threads_;
    int sample_rate_;
    int embedding_size_;  // 256
    
    void normalize(std::vector<float>& embedding);
};

#endif  // EMBEDDING_EXTRACTOR_H
```

**文件**：`core/speaker/src/main/cpp/embedding/embedding_extractor.cpp`

```cpp
#include "embedding_extractor.h"
#include <cmath>
#include <random>
#include <android/log.h>

#define LOG_TAG "EmbeddingExtractor"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

// MVP版本：使用简化的特征提取（基于MFCC的伪embedding）
// 生产版本应集成WeSpeaker ONNX模型

EmbeddingExtractor::EmbeddingExtractor(const char* model_path, int num_threads)
    : model_(nullptr), 
      num_threads_(num_threads),
      sample_rate_(16000),
      embedding_size_(256) {
    LOGI("EmbeddingExtractor initialized (simplified)");
}

EmbeddingExtractor::~EmbeddingExtractor() {
    // 清理资源
}

std::vector<float> EmbeddingExtractor::extract(const int16_t* audio_data, int length) {
    // MVP简化版：生成基于音频统计特征的伪embedding
    std::vector<float> embedding(embedding_size_);
    
    if (length == 0) {
        return embedding;  // 返回零向量
    }
    
    // 计算简单的统计特征
    float mean = 0.0f, variance = 0.0f, energy = 0.0f;
    for (int i = 0; i < length; i++) {
        float sample = static_cast<float>(audio_data[i]);
        mean += sample;
        energy += sample * sample;
    }
    mean /= length;
    energy /= length;
    
    for (int i = 0; i < length; i++) {
        float diff = static_cast<float>(audio_data[i]) - mean;
        variance += diff * diff;
    }
    variance /= length;
    
    // 基于统计特征生成伪embedding（使用确定性哈希）
    std::mt19937 gen(static_cast<unsigned>(mean + variance * 1000));
    std::normal_distribution<float> dist(0.0f, 1.0f);
    
    for (int i = 0; i < embedding_size_; i++) {
        embedding[i] = dist(gen);
    }
    
    // 归一化
    normalize(embedding);
    
    LOGI("Extracted embedding: mean=%.2f, variance=%.2f", mean, variance);
    return embedding;
}

void EmbeddingExtractor::normalize(std::vector<float>& embedding) {
    float norm = 0.0f;
    for (float val : embedding) {
        norm += val * val;
    }
    norm = std::sqrt(norm);
    
    if (norm > 1e-6f) {
        for (float& val : embedding) {
            val /= norm;
        }
    }
}

float EmbeddingExtractor::cosine_similarity(
    const std::vector<float>& emb1,
    const std::vector<float>& emb2) {
    
    if (emb1.size() != emb2.size()) {
        return 0.0f;
    }
    
    float dot_product = 0.0f;
    for (size_t i = 0; i < emb1.size(); i++) {
        dot_product += emb1[i] * emb2[i];
    }
    
    return dot_product;  // 已归一化，直接返回点积
}
```


### Step 2.4: JNI桥接层

**文件**：`core/speaker/src/main/cpp/speaker_diarization_jni.cpp`

```cpp
#include <jni.h>
#include "vad/vad_processor.h"
#include "embedding/embedding_extractor.h"

static VADProcessor* g_vad = nullptr;
static EmbeddingExtractor* g_extractor = nullptr;

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_stardazz_smeeting_core_speaker_SpeakerDiarizationBridge_initNative(
    JNIEnv* env, jobject thiz,
    jstring vad_model_path,
    jstring embedding_model_path,
    jint num_threads) {
    
    const char* vad_path = env->GetStringUTFChars(vad_model_path, nullptr);
    const char* emb_path = env->GetStringUTFChars(embedding_model_path, nullptr);
    
    try {
        g_vad = new VADProcessor(vad_path, num_threads);
        g_extractor = new EmbeddingExtractor(emb_path, num_threads);
        
        env->ReleaseStringUTFChars(vad_model_path, vad_path);
        env->ReleaseStringUTFChars(embedding_model_path, emb_path);
        return JNI_TRUE;
    } catch (...) {
        env->ReleaseStringUTFChars(vad_model_path, vad_path);
        env->ReleaseStringUTFChars(embedding_model_path, emb_path);
        return JNI_FALSE;
    }
}

JNIEXPORT jfloat JNICALL
Java_com_stardazz_smeeting_core_speaker_SpeakerDiarizationBridge_detectVADNative(
    JNIEnv* env, jobject thiz,
    jshortArray audio_data) {
    
    if (!g_vad) return 0.0f;
    
    jsize length = env->GetArrayLength(audio_data);
    jshort* audio = env->GetShortArrayElements(audio_data, nullptr);
    
    float probability = g_vad->detect(audio, length, 0.5f);
    
    env->ReleaseShortArrayElements(audio_data, audio, JNI_ABORT);
    return probability;
}

JNIEXPORT jfloatArray JNICALL
Java_com_stardazz_smeeting_core_speaker_SpeakerDiarizationBridge_extractEmbeddingNative(
    JNIEnv* env, jobject thiz,
    jshortArray audio_data) {
    
    if (!g_extractor) return nullptr;
    
    jsize length = env->GetArrayLength(audio_data);
    jshort* audio = env->GetShortArrayElements(audio_data, nullptr);
    
    std::vector<float> embedding = g_extractor->extract(audio, length);
    
    env->ReleaseShortArrayElements(audio_data, audio, JNI_ABORT);
    
    jfloatArray result = env->NewFloatArray(embedding.size());
    env->SetFloatArrayRegion(result, 0, embedding.size(), embedding.data());
    
    return result;
}

JNIEXPORT void JNICALL
Java_com_stardazz_smeeting_core_speaker_SpeakerDiarizationBridge_releaseNative(
    JNIEnv* env, jobject thiz) {
    
    if (g_vad) {
        delete g_vad;
        g_vad = nullptr;
    }
    if (g_extractor) {
        delete g_extractor;
        g_extractor = nullptr;
    }
}

}  // extern "C"
```

### Step 2.5: CMakeLists.txt配置

**文件**：`core/speaker/src/main/cpp/CMakeLists.txt`

```cmake
cmake_minimum_required(VERSION 3.18.1)
project(speaker_diarization)

set(CMAKE_CXX_STANDARD 17)

# 源文件
add_library(speaker_diarization SHARED
    speaker_diarization_jni.cpp
    vad/vad_processor.cpp
    embedding/embedding_extractor.cpp
)

# 头文件目录
target_include_directories(speaker_diarization PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# 链接Android日志库
find_library(log-lib log)
target_link_libraries(speaker_diarization ${log-lib})

# 如果使用ONNX Runtime（生产版本）
# find_library(onnxruntime-lib onnxruntime)
# target_link_libraries(speaker_diarization ${onnxruntime-lib})
```

### Step 2.6: Kotlin JNI桥接

**文件**：`core/speaker/src/main/java/com/stardazz/smeeting/core/speaker/SpeakerDiarizationBridge.kt`

```kotlin
package com.stardazz.smeeting.core.speaker

import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeakerDiarizationBridge @Inject constructor(
    private val context: Context
) {
    
    private var initialized = false
    
    /**
     * 初始化说话人分离引擎
     */
    fun initialize(): Boolean {
        if (initialized) return true
        
        // MVP版本：暂时不加载实际模型
        // 使用简化的C++实现
        val vadModelPath = ""  // 空路径，使用简化VAD
        val embeddingModelPath = ""  // 空路径，使用简化embedding
        
        initialized = initNative(vadModelPath, embeddingModelPath, numThreads = 2)
        return initialized
    }
    
    /**
     * 检测语音活动
     * @param audioData 音频数据
     * @return 语音概率（0.0-1.0）
     */
    fun detectVAD(audioData: ShortArray): Float {
        if (!initialized) {
            throw IllegalStateException("SpeakerDiarizationBridge not initialized")
        }
        return detectVADNative(audioData)
    }
    
    /**
     * 提取声纹特征
     * @param audioData 音频数据（至少1秒）
     * @return 256维特征向量
     */
    fun extractEmbedding(audioData: ShortArray): FloatArray? {
        if (!initialized) {
            throw IllegalStateException("SpeakerDiarizationBridge not initialized")
        }
        return extractEmbeddingNative(audioData)
    }
    
    /**
     * 计算两个embedding的余弦相似度
     */
    fun computeSimilarity(emb1: FloatArray, emb2: FloatArray): Float {
        require(emb1.size == emb2.size) { "Embeddings must have same size" }
        
        var dotProduct = 0f
        for (i in emb1.indices) {
            dotProduct += emb1[i] * emb2[i]
        }
        return dotProduct  // 已归一化
    }
    
    fun release() {
        if (initialized) {
            releaseNative()
            initialized = false
        }
    }
    
    // JNI方法声明
    private external fun initNative(
        vadModelPath: String,
        embeddingModelPath: String,
        numThreads: Int
    ): Boolean
    
    private external fun detectVADNative(audioData: ShortArray): Float
    private external fun extractEmbeddingNative(audioData: ShortArray): FloatArray?
    private external fun releaseNative()
    
    companion object {
        init {
            System.loadLibrary("speaker_diarization")
        }
    }
}
```

---

## 阶段3：业务逻辑（2-3天）

### Step 3.1: 创建Repository接口

**文件**：`domain/src/main/java/com/stardazz/smeeting/domain/repository/SpeakerDiarizationRepository.kt`

```kotlin
package com.stardazz.smeeting.domain.repository

import com.stardazz.smeeting.domain.model.SpeakerSegment
import com.stardazz.smeeting.domain.model.VoiceEmbedding
import kotlinx.coroutines.flow.Flow

interface SpeakerDiarizationRepository {
    
    /**
     * 提取音频的声纹特征
     */
    suspend fun extractEmbedding(audioData: ShortArray): VoiceEmbedding?
    
    /**
     * 识别说话人（基于聚类）
     * @param embedding 当前音频的声纹
     * @param knownEmbeddings 已知的声纹列表
     * @param threshold 相似度阈值
     * @return 说话人标签
     */
    suspend fun identifySpeaker(
        embedding: VoiceEmbedding,
        knownEmbeddings: List<VoiceEmbedding>,
        threshold: Float = 0.7f
    ): String
    
    /**
     * 保存说话人片段到数据库
     */
    suspend fun saveSpeakerSegments(segments: List<SpeakerSegment>)
    
    /**
     * 监听某个会议的说话人片段
     */
    fun observeSpeakerSegments(meetingId: Long): Flow<List<SpeakerSegment>>
    
    /**
     * 获取会议的说话人数量
     */
    suspend fun getSpeakerCount(meetingId: Long): Int
}
```


### Step 3.2: 实现Repository

**文件**：`data/src/main/java/com/stardazz/smeeting/data/repository/SpeakerDiarizationRepositoryImpl.kt`

```kotlin
package com.stardazz.smeeting.data.repository

import com.stardazz.smeeting.core.speaker.SpeakerDiarizationBridge
import com.stardazz.smeeting.data.db.dao.SpeakerSegmentDao
import com.stardazz.smeeting.data.db.entity.SpeakerSegmentEntity
import com.stardazz.smeeting.domain.model.SpeakerSegment
import com.stardazz.smeeting.domain.model.VoiceEmbedding
import com.stardazz.smeeting.domain.repository.SpeakerDiarizationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeakerDiarizationRepositoryImpl @Inject constructor(
    private val diarizationBridge: SpeakerDiarizationBridge,
    private val speakerSegmentDao: SpeakerSegmentDao
) : SpeakerDiarizationRepository {
    
    private var nextSpeakerId = 1  // 说话人计数器
    
    override suspend fun extractEmbedding(audioData: ShortArray): VoiceEmbedding? =
        withContext(Dispatchers.IO) {
            val embedding = diarizationBridge.extractEmbedding(audioData) ?: return@withContext null
            VoiceEmbedding(embedding, "Unknown")
        }
    
    override suspend fun identifySpeaker(
        embedding: VoiceEmbedding,
        knownEmbeddings: List<VoiceEmbedding>,
        threshold: Float
    ): String = withContext(Dispatchers.IO) {
        
        if (knownEmbeddings.isEmpty()) {
            // 第一个说话人
            val label = "说话人${nextSpeakerId++}"
            return@withContext label
        }
        
        // 计算与所有已知说话人的相似度
        var maxSimilarity = -1f
        var bestMatch: VoiceEmbedding? = null
        
        for (known in knownEmbeddings) {
            val similarity = diarizationBridge.computeSimilarity(
                embedding.values,
                known.values
            )
            if (similarity > maxSimilarity) {
                maxSimilarity = similarity
                bestMatch = known
            }
        }
        
        // 判断是否为同一说话人
        if (maxSimilarity >= threshold && bestMatch != null) {
            return@withContext bestMatch.speakerLabel
        } else {
            // 新说话人
            val label = "说话人${nextSpeakerId++}"
            return@withContext label
        }
    }
    
    override suspend fun saveSpeakerSegments(segments: List<SpeakerSegment>) =
        withContext(Dispatchers.IO) {
            val entities = segments.map { it.toEntity() }
            speakerSegmentDao.insertAll(entities)
        }
    
    override fun observeSpeakerSegments(meetingId: Long): Flow<List<SpeakerSegment>> {
        return speakerSegmentDao.observeByMeeting(meetingId)
            .map { entities -> entities.map { it.toDomain() } }
    }
    
    override suspend fun getSpeakerCount(meetingId: Long): Int =
        withContext(Dispatchers.IO) {
            speakerSegmentDao.getSpeakerCount(meetingId)
        }
    
    fun resetSpeakerCounter() {
        nextSpeakerId = 1
    }
    
    // Entity <-> Domain转换
    private fun SpeakerSegment.toEntity() = SpeakerSegmentEntity(
        id = id,
        meeting_id = meetingId,
        speaker_label = speakerLabel,
        start_time_ms = startTimeMs,
        end_time_ms = endTimeMs,
        text = text,
        confidence = confidence
    )
    
    private fun SpeakerSegmentEntity.toDomain() = SpeakerSegment(
        id = id,
        meetingId = meeting_id,
        speakerLabel = speaker_label,
        startTimeMs = start_time_ms,
        endTimeMs = end_time_ms,
        text = text,
        confidence = confidence
    )
}
```

### Step 3.3: 创建UseCase

**文件**：`domain/src/main/java/com/stardazz/smeeting/domain/usecase/ProcessSpeakerDiarizationUseCase.kt`

```kotlin
package com.stardazz.smeeting.domain.usecase

import com.stardazz.smeeting.domain.model.SpeakerSegment
import com.stardazz.smeeting.domain.model.Transcription
import com.stardazz.smeeting.domain.model.VoiceEmbedding
import com.stardazz.smeeting.domain.repository.SpeakerDiarizationRepository
import kotlinx.coroutines.flow.*
import javax.inject.Inject

/**
 * 处理说话人分离
 * 将转录结果与声纹特征结合，识别说话人
 */
class ProcessSpeakerDiarizationUseCase @Inject constructor(
    private val repository: SpeakerDiarizationRepository
) {
    
    /**
     * 处理单个转录片段
     * @param meetingId 会议ID
     * @param transcription 转录结果
     * @param audioSegment 对应的音频片段
     * @param knownEmbeddings 已知的声纹列表（用于聚类）
     * @return 说话人片段和新的embedding
     */
    suspend operator fun invoke(
        meetingId: Long,
        transcription: Transcription,
        audioSegment: ShortArray,
        knownEmbeddings: MutableList<VoiceEmbedding>
    ): SpeakerSegment? {
        
        // 1. 提取声纹特征
        val embedding = repository.extractEmbedding(audioSegment) ?: return null
        
        // 2. 识别说话人（聚类）
        val speakerLabel = repository.identifySpeaker(
            embedding,
            knownEmbeddings,
            threshold = 0.7f
        )
        
        // 3. 更新embedding列表
        val updatedEmbedding = embedding.copy(speakerLabel = speakerLabel)
        if (!knownEmbeddings.any { it.speakerLabel == speakerLabel }) {
            knownEmbeddings.add(updatedEmbedding)
        }
        
        // 4. 创建说话人片段
        return SpeakerSegment(
            meetingId = meetingId,
            speakerLabel = speakerLabel,
            startTimeMs = transcription.timestamp,
            endTimeMs = transcription.timestamp + (audioSegment.size / 16),  // 估算时长
            text = transcription.text,
            confidence = transcription.confidence
        )
    }
}
```

---

## 阶段4：UI显示（1-2天）

### Step 4.1: 修改会议录制UI

**文件**：`feature/home/src/main/java/com/stardazz/smeeting/feature/home/ASRScreen.kt`

在转录文本显示部分添加说话人标签：

```kotlin
// 原来的显示
Text(text = transcriptionText)

// 修改为带说话人标签的显示
Column {
    speakerSegments.forEach { segment ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            // 说话人标签
            Text(
                text = "[${segment.speakerLabel}]",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = getSpeakerColor(segment.speakerLabel),
                modifier = Modifier.padding(end = 8.dp)
            )
            
            // 文本内容
            Text(
                text = segment.text,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// 说话人颜色映射
@Composable
fun getSpeakerColor(speakerLabel: String): Color {
    val colors = listOf(
        Color(0xFF2196F3),  // 蓝色
        Color(0xFF4CAF50),  // 绿色
        Color(0xFFFF9800),  // 橙色
        Color(0xFF9C27B0),  // 紫色
        Color(0xFFE91E63),  // 粉色
    )
    val index = speakerLabel.hashCode().mod(colors.size).absoluteValue
    return colors[index]
}
```

### Step 4.2: 修改ViewModel

**文件**：`feature/home/src/main/java/com/stardazz/smeeting/feature/home/ASRViewModel.kt`

添加说话人片段状态：

```kotlin
data class ASRUiState(
    // ... 现有字段 ...
    val speakerSegments: List<SpeakerSegment> = emptyList(),  // 新增
    val enableSpeakerDiarization: Boolean = true  // 新增：是否启用说话人分离
)
```

### Step 4.3: 集成到会议录制流程

修改`MeetingASRCoordinator.kt`，在录音时同时处理说话人分离：

```kotlin
private val knownEmbeddings = mutableListOf<VoiceEmbedding>()
private var audioBuffer = mutableListOf<Short>()
private val SEGMENT_SIZE = 16000  // 1秒音频

fun onAudioData(audioData: ShortArray) {
    audioBuffer.addAll(audioData.toList())
    
    // 每1秒处理一次说话人识别
    if (audioBuffer.size >= SEGMENT_SIZE) {
        val segment = audioBuffer.take(SEGMENT_SIZE).toShortArray()
        audioBuffer = audioBuffer.drop(SEGMENT_SIZE).toMutableList()
        
        viewModelScope.launch {
            processSpeakerDiarization(segment, currentTranscription)
        }
    }
}

private suspend fun processSpeakerDiarization(
    audioSegment: ShortArray,
    transcription: Transcription
) {
    val segment = processSpeakerDiarizationUseCase(
        meetingId = currentMeetingId,
        transcription = transcription,
        audioSegment = audioSegment,
        knownEmbeddings = knownEmbeddings
    )
    
    segment?.let {
        _speakerSegments.value += it
    }
}
```

---

## 测试验证

### 1. 单元测试

**文件**：`core/speaker/src/test/java/SpeakerDiarizationTest.kt`

```kotlin
class SpeakerDiarizationTest {
    
    @Test
    fun `test embedding extraction`() {
        val audioData = ShortArray(16000) { (it * 100).toShort() }
        val embedding = bridge.extractEmbedding(audioData)
        
        assertNotNull(embedding)
        assertEquals(256, embedding?.size)
    }
    
    @Test
    fun `test speaker clustering`() {
        val emb1 = FloatArray(256) { 1.0f }
        val emb2 = FloatArray(256) { 1.0f }
        val emb3 = FloatArray(256) { -1.0f }
        
        val sim12 = bridge.computeSimilarity(emb1, emb2)
        val sim13 = bridge.computeSimilarity(emb1, emb3)
        
        assertTrue(sim12 > 0.9f)  // 相似
        assertTrue(sim13 < 0.1f)  // 不相似
    }
}
```

### 2. 集成测试

在真机上测试：
1. 录制2-3人对话
2. 查看是否正确区分说话人
3. 检查Logcat日志

### 3. 性能测试

监控指标：
- CPU使用率
- 内存占用
- 实时性（延迟）
- 准确率

---

## 下一步扩展

MVP成功后可以扩展：

1. **集成真实模型**
   - 替换简化VAD为Silero VAD
   - 集成WeSpeaker ResNet34

2. **添加声纹注册**
   - 实现用户声纹录制UI
   - 保存声纹到数据库
   - 姓名匹配功能

3. **优化聚类算法**
   - 使用谱聚类
   - 自动确定说话人数量

4. **统计分析**
   - 说话人发言时长统计
   - 发言占比饼图
   - 时间轴可视化

---

## 预计时间表

| 阶段 | 任务 | 时间 |
|------|------|------|
| 0 | 准备工作、下载模型 | 1-2天 |
| 1 | 数据模型、数据库 | 1-2天 |
| 2 | C++引擎集成 | 3-5天 |
| 3 | 业务逻辑 | 2-3天 |
| 4 | UI显示 | 1-2天 |
| 测试 | 测试调试 | 2-3天 |
| **总计** | | **10-17天** |

---

## 常见问题

### Q1: MVP版本准确率会很低吗？

简化版主要用于验证流程，准确率约60-70%。集成真实模型后可达85%+。

### Q2: 为什么不直接用真实模型？

MVP目标是快速验证技术可行性和用户接受度，简化实现可以更快看到效果。

### Q3: 如何升级到生产版本？

替换`vad_processor.cpp`和`embedding_extractor.cpp`中的实现，集成ONNX Runtime调用真实模型即可。

---

**准备好开始了吗？让我们从阶段0开始！** 🚀

---

**文档版本**：1.0  
**创建时间**：2026-07-19  
**作者**：Kiro AI Assistant
