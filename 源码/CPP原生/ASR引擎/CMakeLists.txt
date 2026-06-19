cmake_minimum_required(VERSION 3.22.1)
project("kotlin_asr_with_ncnn")

set(LIBRARY_NAME ncnn_asr)

find_library(log-lib log)
find_library(android-lib android)
find_library(vulkan-lib vulkan)

find_package(OpenMP REQUIRED)

include(FetchContent)

set(kaldi_native_fbank_URL  "https://github.com/csukuangfj/kaldi-native-fbank/archive/refs/tags/v1.22.3.tar.gz")
set(kaldi_native_fbank_URL2 "https://hf-mirror.com/csukuangfj/sherpa-ncnn-cmake-deps/resolve/main/kaldi-native-fbank-1.22.3.tar.gz")
set(kaldi_native_fbank_HASH "SHA256=9176cc66fc7ce1edf85cf355b06e320c57db6297df74277f575183468893cf61")

set(KALDI_NATIVE_FBANK_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(KALDI_NATIVE_FBANK_BUILD_PYTHON OFF CACHE BOOL "" FORCE)
set(KALDI_NATIVE_FBANK_ENABLE_CHECK OFF CACHE BOOL "" FORCE)

FetchContent_Declare(kaldi_native_fbank
  URL ${kaldi_native_fbank_URL} ${kaldi_native_fbank_URL2}
  URL_HASH ${kaldi_native_fbank_HASH}
)

FetchContent_GetProperties(kaldi_native_fbank)
if(NOT kaldi_native_fbank_POPULATED)
  message(STATUS "Downloading kaldi-native-fbank ...")
  FetchContent_Populate(kaldi_native_fbank)
endif()
message(STATUS "kaldi-native-fbank source dir: ${kaldi_native_fbank_SOURCE_DIR}")

include_directories(${kaldi_native_fbank_SOURCE_DIR})

set(ROOT_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../../../../..)
set(SHERPA_SRC ${ROOT_DIR}/sherpa-ncnn/sherpa-ncnn/csrc)
set(NCNN_JNILIBS ${CMAKE_CURRENT_SOURCE_DIR}/jniLibs/${ANDROID_ABI}/libncnn.a)
set(NCNN_VULKAN_DIR ${CMAKE_CURRENT_SOURCE_DIR}/ncnn-20260113-android-vulkan/${ANDROID_ABI})
set(NCNN_VULKAN_INCLUDE ${NCNN_VULKAN_DIR}/include/ncnn)

if(ANDROID_ABI STREQUAL "armeabi-v7a")
  set(SHERPA_BUILD_ABI armv7-eabi)
else()
  set(SHERPA_BUILD_ABI ${ANDROID_ABI})
endif()

# Vulkan-enabled ncnn is required (sherpa-ncnn sources call get_gpu_count etc.)
message(STATUS "Using libncnn.a from Vulkan package: ${NCNN_VULKAN_DIR}")
set(NCNN_INCLUDE ${NCNN_VULKAN_DIR}/include/ncnn)
add_library(ncnn STATIC IMPORTED)
set_target_properties(ncnn PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libncnn.a)
set(NCNN_NEED_GLSLANG ON)

include_directories(${ROOT_DIR}/sherpa-ncnn ${NCNN_INCLUDE})
if(NCNN_NEED_GLSLANG)
  add_library(glslang STATIC IMPORTED)
  set_target_properties(glslang PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libglslang.a)
  add_library(SPIRV STATIC IMPORTED)
  set_target_properties(SPIRV PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libSPIRV.a)
  add_library(OSDependent STATIC IMPORTED)
  set_target_properties(OSDependent PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libOSDependent.a)
  add_library(MachineIndependent STATIC IMPORTED)
  set_target_properties(MachineIndependent PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libMachineIndependent.a)
  add_library(GenericCodeGen STATIC IMPORTED)
  set_target_properties(GenericCodeGen PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libGenericCodeGen.a)
  add_library(glslang-default-resource-limits STATIC IMPORTED)
  set_target_properties(glslang-default-resource-limits PROPERTIES IMPORTED_LOCATION ${NCNN_VULKAN_DIR}/lib/libglslang-default-resource-limits.a)
endif()

add_library(kaldi-native-fbank-core STATIC IMPORTED)
set_target_properties(kaldi-native-fbank-core PROPERTIES IMPORTED_LOCATION ${CMAKE_CURRENT_SOURCE_DIR}/jniLibs/${ANDROID_ABI}/libkaldi-native-fbank-core.a)

add_library(kissfft-float STATIC IMPORTED)
set_target_properties(kissfft-float PROPERTIES IMPORTED_LOCATION ${CMAKE_CURRENT_SOURCE_DIR}/jniLibs/${ANDROID_ABI}/libkissfft-float.a)
set(SHERPA_NCNN_CORE_SRCS
    ${SHERPA_SRC}/context-graph.cc
    ${SHERPA_SRC}/conv-emformer-model.cc
    ${SHERPA_SRC}/decoder.cc
    ${SHERPA_SRC}/endpoint.cc
    ${SHERPA_SRC}/features.cc
    ${SHERPA_SRC}/file-utils.cc
    ${SHERPA_SRC}/greedy-search-decoder.cc
    ${SHERPA_SRC}/hypothesis.cc
    ${SHERPA_SRC}/lstm-model.cc
    ${SHERPA_SRC}/math.cc
    ${SHERPA_SRC}/meta-data.cc
    ${SHERPA_SRC}/model.cc
    ${SHERPA_SRC}/modified-beam-search-decoder.cc
    ${SHERPA_SRC}/parse-options.cc
    ${SHERPA_SRC}/poolingmodulenoproj.cc
    ${SHERPA_SRC}/recognizer.cc
    ${SHERPA_SRC}/resample.cc
    ${SHERPA_SRC}/simpleupsample.cc
    ${SHERPA_SRC}/stack.cc
    ${SHERPA_SRC}/stream.cc
    ${SHERPA_SRC}/symbol-table.cc
    ${SHERPA_SRC}/tensorasstrided.cc
    ${SHERPA_SRC}/text-utils.cc
    ${SHERPA_SRC}/version.cc
    ${SHERPA_SRC}/wave-reader.cc
    ${SHERPA_SRC}/wave-writer.cc
    ${SHERPA_SRC}/zipformer-model.cc
)

add_library(${LIBRARY_NAME} SHARED
    kotlin_asr_with_ncnn.cpp
    ${SHERPA_NCNN_CORE_SRCS}
)

set_target_properties(${LIBRARY_NAME} PROPERTIES LINK_FLAGS "-static-openmp")
target_compile_options(${LIBRARY_NAME} PRIVATE -fno-rtti)

set(NCNN_LIBS ncnn kaldi-native-fbank-core kissfft-float OpenMP::OpenMP_CXX ${log-lib} ${android-lib} atomic)
if(NCNN_NEED_GLSLANG)
  list(APPEND NCNN_LIBS glslang MachineIndependent GenericCodeGen SPIRV OSDependent glslang-default-resource-limits ${vulkan-lib})
endif()
target_link_libraries(${LIBRARY_NAME} ${NCNN_LIBS})