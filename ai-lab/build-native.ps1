param([ValidateSet("x86_64","arm64-v8a")][string]$Abi="arm64-v8a",
    [string]$Ndk="$PSScriptRoot/../.gradle/toolchain/android-ndk-r27c",
    [string]$Cmake="$PSScriptRoot/../.gradle/cmake/bin",
    [int]$Jobs=6)
$ErrorActionPreference="Stop"
$root=(Resolve-Path "$PSScriptRoot/..").Path.Replace('\','/')
$bin=(Resolve-Path $Cmake).Path.Replace('\','/')
$ndkRoot=(Resolve-Path $Ndk).Path.Replace('\','/')
$build="$root/.gradle/native-$Abi"
$llama="$root/.gradle/llama"
if (!(Test-Path "$llama/include/llama.h")) { throw "Extract pinned llama.cpp into .gradle/llama first" }
& "$bin/cmake.exe" -S "$root/app/src/main/cpp" -B $build -G Ninja "-DCMAKE_MAKE_PROGRAM=$bin/ninja.exe" "-DCMAKE_TOOLCHAIN_FILE=$ndkRoot/build/cmake/android.toolchain.cmake" "-DLLAMA_DIR=$llama" "-DANDROID_ABI=$Abi" -DANDROID_PLATFORM=android-26 -DANDROID_STL=c++_static -DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON -DCMAKE_BUILD_TYPE=Release
if ($LASTEXITCODE) { throw "CMake configuration failed" }
& "$bin/cmake.exe" --build $build --target yatralm --parallel $Jobs
if ($LASTEXITCODE) { throw "Native compilation failed" }
$out="$root/app/src/main/jniLibs/$Abi"
New-Item -Type Directory -Force $out | Out-Null
& "$ndkRoot/toolchains/llvm/prebuilt/windows-x86_64/bin/llvm-strip.exe" -o "$out/libyatralm.so" "$build/libyatralm.so"
if ($LASTEXITCODE) { throw "Library packaging failed" }
