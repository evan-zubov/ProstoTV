$ErrorActionPreference='Stop'
$libs=@('exoplayer','common','container','datasource','decoder','extractor','database','exoplayer-hls','exoplayer-dash')|ForEach-Object {"androidx/media3/media3-$_/1.5.1/media3-$_-1.5.1.aar"}
$libs+=@('androidx/core/core/1.10.1/core-1.10.1.aar','androidx/collection/collection/1.1.0/collection-1.1.0.jar','androidx/annotation/annotation/1.3.0/annotation-1.3.0.jar','androidx/exifinterface/exifinterface/1.3.6/exifinterface-1.3.6.aar','com/google/guava/guava/33.3.1-android/guava-33.3.1-android.jar','com/google/guava/failureaccess/1.0.2/failureaccess-1.0.2.jar')
$libs | ForEach-Object -Parallel {
$url=if($_.StartsWith('com/')){"https://repo.maven.apache.org/maven2/$_"}else{"https://dl.google.com/dl/android/maven2/$_"}
$f=Split-Path $_ -Leaf
curl.exe -fsSL --retry 2 $url -o lib/$f
if($f.EndsWith('.aar')){tar.exe -xf lib/$f -O classes.jar > "lib/$f.jar"}
} -ThrottleLimit 6
