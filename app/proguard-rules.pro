# Release minification (R8) on since v1.2.1, with resource shrinking.
# -dontobfuscate: Done is public GPL source, so obfuscation protects
# nothing; keeping original names makes user-pasted crash traces readable
# without a mapping file. mapping.txt is still attached to the GitHub
# release for inlined frames. No broad keeps: AndroidX consumer rules and
# manifest keeps cover MainActivity/ScreenLockService; DataStore's
# protobuf keep rule ships in datastore-preferences-core.
-dontobfuscate
