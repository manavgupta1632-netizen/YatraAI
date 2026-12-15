# Windows setup

## CP6 · Guide checks

In My Trips → Plan a trip offline enter Kashi or काशी. Expand Varanasi · View offline guide. Confirm the district source and review date are visible. Try “Mysore mein kya dekhu?” in local chat, expand the Mysuru guide below the answer and reopen the chat from History. Source websites require connectivity. No account or additional guide download is needed.

## CP5 · Offline itinerary

Open My Trips → Plan a trip offline, or type a request in Assistant and tap Plan a trip offline. Confirm destination, days and budget before creating. Try Puri for 2 days under ₹5,000. Tap entries to edit costs, add return fares and check the remaining amount. Enter “Make it 3 days under ₹6,000” in the revision box. Save, close and reopen from My Trips → Edit itinerary. Use the same action to save changes. Starter allowances are ₹600 per day for meals and local transport plus ₹1,000 per night. Replace these illustrative values with your estimates. Zero-cost stops can still require entry fees.

## CP4C · Paired Lite models

Install Q4 and Q5 from Assistant → History. Select Q4 again to keep it active. The test reads both without changing the selection. Use an authorized USB ARM64 phone with the debug and Android test APKs built from this checkout. The test uses fixed local prompts and saves their outputs in private storage. Allow a few minutes, leave USB connected and avoid running other workloads.

```powershell
$adb = "$env:USERPROFILE\AppData\Local\Android\Sdk\platform-tools\adb.exe"
& $adb -d shell am instrument -w -e compareLite yes -e class com.yatra.ai.LiteComparison com.yatra.ai.test/androidx.test.runner.AndroidJUnitRunner
& $adb -d exec-out run-as com.yatra.ai cat no_backup/cp4c.jsonl | Set-Content -Encoding utf8 .gradle/comparison.jsonl
.\ai-lab\compare-lite.ps1 -File .gradle/comparison.jsonl
```

For the idle control use the supervised procedure below with `-e idle yes` in addition to `-e unplugged yes`. Read `no_backup/cp4c-idle.csv` instead. The same wake lock is held and the app samples the device without running inference. Compare measurements with similar starting charge, thermal state and connectivity.

## CP4B · Physical Android testing

1. Use one ARM64 Android phone with Android 8+ and about 2 GB of free storage. Open Settings → About phone → Build number. Some manufacturers put this under Software information. Tap seven times, enter your PIN on the phone if prompted, then enable USB debugging in Developer options. Leave OEM unlocking off.
2. Connect the unlocked phone with a USB data cable. Approve the debugging prompt only for your own computer. If Windows shows no phone, try a data cable, File transfer mode or the manufacturer's USB driver. See [Android device setup](https://developer.android.com/studio/run/device).
3. Open PowerShell at the project root. The helper targets a single USB phone via adb -d, so the emulator may remain open. Check is read-only. Prepare installs the debug app and instrumentation APKs and copies the already verified PC model to Downloads. It preserves existing files. The helper needs this workspace's .gradle/lite.gguf and built APKs.

```powershell
.\ai-lab\phone-test.ps1 -Action Check
.\ai-lab\phone-test.ps1 -Action Prepare
```

4. On the phone select Assistant → History → Q4_K_M → Import and choose Qwen3.5-0.8B-Q4_K_M.gguf from Downloads. Keep the page visible until verification finishes. Once imported, the Downloads copy is optional. Select New offline chat. Confirm Yatri · YatraLM. Avoid Live.
5. When ready to disconnect mobile service, enable airplane mode, switch Wi-Fi off and leave USB connected. Finish any open chat before instrumentation, which restarts the app. Run the following.

```powershell
.\ai-lab\phone-test.ps1 -Action Benchmark
```

6. The three fixed prompts measure first output, approximate decode rate, sampled process PSS, charge counter and thermal status. They log only benchmark replies. A USB-charging run cannot measure battery drain. Use the separate [device protocol](YATRALM.md#device-benchmark-protocol) before concluding battery or sustained thermal performance. Check a follow-up and saved history after restart. Restore connectivity and disable USB debugging when finished.

No backend, cloud key, Adaption credits, OEM unlocking or root needed.

### CP4B supervised battery run

The test uses a time-limited partial wake lock in debug builds so the display can sleep. It does not request a release wake lock. After reconnection, run `.\ai-lab\read-energy.ps1` to summarize the private CSV. The script accepts `-File` for saved measurements. Decode rate excludes first-token latency and incomplete runs. PSS is sampled once per generation at first output. Treat the largest reading as a sampled value, not the true process peak.

Run only when the owner is ready to unplug. Install current debug and test APKs, import Q4 and verify that local chat works first. Keep screen brightness and network state consistent, put the device on a clear surface and avoid other activity. The opt-in test writes only measurements into the debug app's private storage. Starting a new run replaces that measurement file.

```powershell
$adb = "$env:USERPROFILE\AppData\Local\Android\Sdk\platform-tools\adb.exe"
& $adb -d shell am instrument -e unplugged yes -e class com.yatra.ai.UnpluggedTest com.yatra.ai.test/androidx.test.runner.AndroidJUnitRunner
& $adb -d shell run-as com.yatra.ai cat no_backup/cp4b-energy.csv
```

After the file says waiting, disconnect within two minutes. The test generates repeated local Puri answers for up to 15 minutes. Reconnect early to stop. The test also stops at 20% battery or below, severe thermal status, or a battery reading of 40 °C or higher. Reconnect after 16 minutes and repeat the cat command. Verify the final status and elapsed time. An incomplete file can indicate process suspension. A loaded run measures whole-device consumption. Compare with a matched idle run before attributing drain to inference.

## YatraLM Lite

Use an ARM64 Android phone or x86_64 emulator with at least 2 GB RAM (more recommended). Allow at least 650 MB free for Q4 or 700 MB for Q5 plus space for any existing weights and import source. No Ktor, credentials or USB port forwarding required for local chat.

1. Install the debug APK. In the final forest onboarding scene or Assistant → History, choose Q4_K_M. Download while connected, or use Android's document picker to import [the exact GGUF](https://huggingface.co/unsloth/Qwen3.5-0.8B-GGUF/blob/6ab461498e2023f6e3c1baea90a8f0fe38ab64d0/Qwen3.5-0.8B-Q4_K_M.gguf). Keep the page visible during installation. Resume interrupted downloads manually. An interrupted import must be selected again.
2. After verification choose New offline chat in History. Confirm the header shows Yatri · YatraLM. Enable airplane mode and turn Wi-Fi off. Try “Which state is Puri in?” and “Plan two days there for ₹5,000.” Restart and reopen History. Live and Test Ktor buttons are optional debug paths.
3. For the instrumented smoke test install Q4, enable airplane mode, disable Wi-Fi and run the following from the root with the target selected. A skipped test is not a pass.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.yatra.ai.OfflineProof"
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" logcat -d -s YatraProof:I
```

### Rebuild JNI on Windows

Both ABI libraries are packaged under app/src/main/jniLibs. Gradle packages these binaries without downloading a model. For native edits, install NDK r27c and Android CMake 3.31.6 with Ninja. Extract [llama.cpp at the pinned revision](https://github.com/ggml-org/llama.cpp/archive/4530d1c836d84d77a9956e2f2d7d575cf0ccb0b2.tar.gz) into .gradle/llama with include/llama.h directly under that folder. Run the following, passing -Ndk and -Cmake (bin directory) if installed elsewhere.

```powershell
.\ai-lab\build-native.ps1 -Abi x86_64
.\ai-lab\build-native.ps1 -Abi arm64-v8a
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

See [YatraLM](YATRALM.md) for benchmark and training gates. Earlier CP3 and CP4 server instructions below apply only to explicit debug modes.

## Android Studio

1. Open the root folder in Android Studio and allow Gradle sync.
2. In **Tools → SDK Manager**, install Android SDK Platform 37, Build-Tools 36.0.0, and Platform-Tools if missing. Let Android Studio generate `local.properties` with the local SDK path. [Android Gradle Plugin 9.5 compatibility](https://developer.android.com/build/releases/agp-9-5-0-release-notes#compatibility)
3. The existing Gradle wrapper uses Gradle 9.6.0 with a JDK 25 daemon. For PowerShell, point `JAVA_HOME` at an installed JDK so the wrapper can start. Gradle selects its daemon JDK using `gradle/gradle-daemon-jvm.properties`. The workspace's provisioned Temurin 25 is available at `$env:USERPROFILE\.gradle\jdks\eclipse_adoptium-25-amd64-windows.2`.
4. Select the `app` run configuration and choose a device in **Tools → Device Manager** or connect a phone with USB debugging. The device can run API 26 or newer.

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.gradle\jdks\eclipse_adoptium-25-amd64-windows.2"
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`. For a manual smoke test, open **Assistant** with **Plan a trip**, open **My Trips** from Explore, and switch to Dark under **Profile**. Stop and relaunch the app to verify that the preference persists. Toggle **Reduce motion** to check that Yatri rests. On first launch finish or skip the tour. Profile offers **Replay introduction**. Try **Puri for ₹5,000**, open the plan, choose **Save to journal** and restart. Check **My Trips** for the saved sample. Completed exchanges are saved in Room. The CP2B photographs, artwork and fonts are bundled. No service account or API key is required.

Git 2.51 is installed. The project folder starts without a repository. Initialize Git from Android Studio or with `git init` when you are ready to track it. The default `python` command resolves to the Windows Store alias, and uv already manages Python 3.11.18 on this machine. For later AI lab work, use `uv run --python 3.11 python --version` to select the installed interpreter.

## CP2C acceptance

Install over the previous debug build to exercise the Room upgrade. In My Trips choose Add personal journey, choose Puri and save. Mark completed and open Profile. Expect an Odisha stamp and First adventure. Tap the tree to inspect milestones. Undo completion in My Trips. Saved should stay constant. Try larger system text and Reduce motion. No account or new SDK is needed.

## CP3 local chat

Start the Android emulator or connect one USB-debugging phone. In a PowerShell terminal at the project root run the following. Keep this terminal open.

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.gradle\jdks\eclipse_adoptium-25-amd64-windows.2"
.\gradlew.bat :backend:run
```

In another PowerShell terminal check health and forward the device's loopback port to the PC.

```powershell
Invoke-RestMethod http://127.0.0.1:8080/health
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

Run the Android debug app. Try Puri, Show costs and Mountains instead. Repeat the reverse command after reconnecting the device. With several devices, put `-s SERIAL` before reverse. Stop the server with Ctrl+C. Use Retry after reconnecting or Use offline sample to continue locally. Release builds use offline samples. No Adaption key is required.

Run `.\gradlew.bat :backend:test :app:testDebugUnitTest :app:assembleDebug` to verify both modules.

## CP4 live chat

1. Stop any previous backend on port 8080. Open PowerShell at the project root. Use the JDK above.
2. Run the following script and paste the key only at the hidden prompt. The script builds the distribution before requesting the key. It passes the key through the child server environment. Keep the terminal open and press Ctrl+C to stop.

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.gradle\jdks\eclipse_adoptium-25-amd64-windows.2"
.\backend\run-live.ps1
```

The default is gemma-4-26b-a4b-it. To use an existing Inference Stack instead, start the script with `-Model 'stack/your-slug'`. Tool calls, self-improvement and agentic memory are disabled for CP4.

3. In another PowerShell terminal, start the emulator or connect a USB debugging device and run the following.

```powershell
Invoke-RestMethod http://127.0.0.1:8080/health
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

Health should show mock false. This only checks configuration. Run the debug app, then Assistant → History → New live chat. Sending and retrying use credits. Each live request sends the current message and up to four recent complete exchanges to Adaption. The first paid test can ask for a three-day Puri plan from Bhubaneswar, followed by “इसे दो दिन का बनाओ”. Check the response language, the retained origin and the account usage. Use the CP3 launcher for mock-only operation.

### CP4 troubleshooting with multiple emulators

If ADB reports "more than one device/emulator", even an offline entry can cause this. Keep the live server running. In PowerShell run the following, replacing emulator-5556 with the serial marked device for the intended emulator.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
& $adb -s emulator-5556 reverse tcp:8080 tcp:8080
& $adb -s emulator-5556 reverse --list
```

Repeat after an emulator restart if the mapping disappears. The health endpoint confirms server mode only. Retry in live chat can use credits.
