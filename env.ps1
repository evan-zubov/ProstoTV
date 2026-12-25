$ErrorActionPreference='Stop'
$env:JAVA_HOME=(Get-ChildItem -Directory ../jdk-*).FullName
$env:Path="$env:JAVA_HOME\bin;$(Resolve-Path ../android-14);$env:Path"
$api=(Resolve-Path ../android-34/android.jar).Path
$libs=(Get-ChildItem lib/*.jar).FullName
