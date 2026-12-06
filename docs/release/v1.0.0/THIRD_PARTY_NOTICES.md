# Third-party notices — release preparation inventory

EIDO-owned code and documentation are licensed under MIT by explicit owner decision on 2026-12-06. See the repository LICENSE and the LICENSE.txt release asset. This inventory preserves separate upstream attribution; it is not a completed legal compatibility audit.

- Manrope: SIL Open Font License, full existing text in licenses/Manrope-OFL.txt. Fonts are bundled in the app resources.
- Qwen3 0.6B: Apache-2.0, optional separately downloaded weights; exact revision/hash in IntegratedModel.
- LiteRT-LM 0.20.0: retain upstream runtime and bundled-native notices; its complete AAR-supplied native notices are preserved in licenses/dependencies.
- Tesseract4Android 4.9.0: Apache-2.0 upstream project; bundled Tesseract 5.5.1, Leptonica 1.85.0 and native image components retain their own notices. The missing POM license metadata is supplemented by LICENSE at upstream 4.9.0 commit 15c534717b1cb58261b58d4e4c1200c7f81f668c.
- tessdata_fast English/Spanish at 87416418657359cb625c412a48b6e1d6d41c29bd: Apache-2.0, optional downloaded data outside APK/Git.
- Owner-provided EIDO logos remain owner assets; no public trademark/relicensing grant is inferred.

Collected full texts are bundled in the APK assets from `licenses/`, including the exact LiteRT-LM AAR LICENSE and 2.1 MB THIRD_PARTY_NOTICE, the OCR wrapper/Tesseract/Leptonica/libpng/libjpeg upstream notices and Manrope OFL. Extraction manifests retain artifact/source hashes. Collection is technical evidence; owner legal approval remains separate. Maven metadata below is observed in the cached POM hierarchy, not independently determined legal permission. Missing values are explicit.

| Resolved component | Observed license metadata |
| --- | --- |
| androidx.activity:activity:1.12.0 | The Apache Software License, Version 2.0 |
| androidx.activity:activity-compose:1.12.0 | The Apache Software License, Version 2.0 |
| androidx.activity:activity-ktx:1.12.0 | The Apache Software License, Version 2.0 |
| androidx.annotation:annotation-experimental:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.annotation:annotation-jvm:1.10.0 | The Apache Software License, Version 2.0 |
| androidx.appcompat:appcompat:1.7.1 | The Apache Software License, Version 2.0 |
| androidx.appcompat:appcompat-resources:1.7.1 | The Apache Software License, Version 2.0 |
| androidx.appfunctions:appfunctions:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.appsearch:appsearch:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.appsearch:appsearch-platform-storage:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.arch.core:core-common:2.2.0 | The Apache Software License, Version 2.0 |
| androidx.arch.core:core-runtime:2.2.0 | The Apache Software License, Version 2.0 |
| androidx.autofill:autofill:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.biometric:biometric:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.camera.featurecombinationquery:featurecombinationquery:1.5.1 | The Apache Software License, Version 2.0 |
| androidx.camera:camera-camera2:1.5.1 | The Apache Software License, Version 2.0 |
| androidx.camera:camera-core:1.5.1 | The Apache Software License, Version 2.0; BSD License |
| androidx.camera:camera-lifecycle:1.5.1 | The Apache Software License, Version 2.0 |
| androidx.camera:camera-video:1.5.1 | The Apache Software License, Version 2.0 |
| androidx.camera:camera-view:1.5.1 | The Apache Software License, Version 2.0 |
| androidx.collection:collection-jvm:1.6.0 | The Apache Software License, Version 2.0 |
| androidx.collection:collection-ktx:1.6.0 | The Apache Software License, Version 2.0 |
| androidx.compose.animation:animation-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.animation:animation-core-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.foundation:foundation-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.foundation:foundation-layout-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.material3:material3-android:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.compose.material3:material3-ripple-android:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.compose.material:material-icons-core-android:1.7.8 | The Apache Software License, Version 2.0 |
| androidx.compose.material:material-icons-extended-android:1.7.8 | The Apache Software License, Version 2.0 |
| androidx.compose.material:material-ripple-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.runtime:runtime-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.runtime:runtime-annotation-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.runtime:runtime-retain-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.runtime:runtime-saveable-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.ui:ui-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.ui:ui-geometry-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.ui:ui-graphics-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.ui:ui-text-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.ui:ui-unit-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.compose.ui:ui-util-android:1.13.0 | The Apache Software License, Version 2.0 |
| androidx.concurrent:concurrent-futures:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.concurrent:concurrent-futures-ktx:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.core:core:1.19.0 | The Apache Software License, Version 2.0 |
| androidx.core:core:1.19.0 | The Apache Software License, Version 2.0 |
| androidx.core:core-ktx:1.19.0 | The Apache Software License, Version 2.0 |
| androidx.core:core-viewtree:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.cursoradapter:cursoradapter:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.customview:customview:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.customview:customview-poolingcontainer:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.datastore:datastore-android:1.1.7 | The Apache Software License, Version 2.0 |
| androidx.datastore:datastore-core-android:1.1.7 | The Apache Software License, Version 2.0 |
| androidx.datastore:datastore-core-okio-jvm:1.1.7 | The Apache Software License, Version 2.0 |
| androidx.datastore:datastore-preferences-android:1.1.7 | The Apache Software License, Version 2.0 |
| androidx.datastore:datastore-preferences-core-android:1.1.7 | The Apache Software License, Version 2.0 |
| androidx.datastore:datastore-preferences-external-protobuf:1.1.7 | BSD-3-Clause |
| androidx.datastore:datastore-preferences-proto:1.1.7 | The Apache Software License, Version 2.0 |
| androidx.drawerlayout:drawerlayout:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.emoji2:emoji2:1.7.0 | The Apache Software License, Version 2.0 |
| androidx.emoji2:emoji2-views-helper:1.7.0 | The Apache Software License, Version 2.0 |
| androidx.exifinterface:exifinterface:1.3.2 | The Apache Software License, Version 2.0 |
| androidx.fragment:fragment:1.5.4 | The Apache Software License, Version 2.0 |
| androidx.fragment:fragment:1.5.4 | The Apache Software License, Version 2.0 |
| androidx.graphics:graphics-path:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.graphics:graphics-shapes-android:1.0.1 | The Apache Software License, Version 2.0 |
| androidx.interpolator:interpolator:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-common-java8:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-common-jvm:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-livedata:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-livedata:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-livedata-core:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-livedata-core-ktx:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-process:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-runtime-android:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-runtime-compose-android:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-runtime-ktx-android:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-service:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-viewmodel:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-viewmodel-android:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-viewmodel-compose-android:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.lifecycle:lifecycle-viewmodel-savedstate-android:2.10.0 | The Apache Software License, Version 2.0 |
| androidx.loader:loader:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.navigationevent:navigationevent-android:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.navigationevent:navigationevent-compose-android:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.profileinstaller:profileinstaller:1.4.0 | The Apache Software License, Version 2.0 |
| androidx.resourceinspection:resourceinspection-annotation:1.0.1 | The Apache Software License, Version 2.0 |
| androidx.room:room-common-jvm:2.8.5 | The Apache Software License, Version 2.0 |
| androidx.room:room-ktx:2.8.5 | The Apache Software License, Version 2.0 |
| androidx.room:room-runtime-android:2.8.5 | The Apache Software License, Version 2.0 |
| androidx.savedstate:savedstate-android:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.savedstate:savedstate-compose-android:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.savedstate:savedstate-ktx:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.sqlite:sqlite-android:2.6.2 | The Apache Software License, Version 2.0 |
| androidx.sqlite:sqlite-framework-android:2.6.2 | The Apache Software License, Version 2.0 |
| androidx.startup:startup-runtime:1.1.1 | The Apache Software License, Version 2.0 |
| androidx.tracing:tracing:1.2.0 | The Apache Software License, Version 2.0 |
| androidx.tracing:tracing-ktx:1.2.0 | The Apache Software License, Version 2.0 |
| androidx.vectordrawable:vectordrawable:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.vectordrawable:vectordrawable-animated:1.1.0 | The Apache Software License, Version 2.0 |
| androidx.versionedparcelable:versionedparcelable:1.1.1 | The Apache Software License, Version 2.0 |
| androidx.viewpager:viewpager:1.0.0 | The Apache Software License, Version 2.0 |
| androidx.window:window:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.window:window-core-android:1.5.0 | The Apache Software License, Version 2.0 |
| androidx.work:work-runtime:2.9.1 | The Apache Software License, Version 2.0 |
| com.google.ai.edge.litert:litert:2.4.0 | The Apache Software License, Version 2.0 |
| com.google.ai.edge.litert:litert-api:2.4.0 | The Apache Software License, Version 2.0 |
| com.google.ai.edge.litert:litert-gpu:2.4.0 | The Apache Software License, Version 2.0 |
| com.google.ai.edge.litertlm:litertlm-android:0.20.0 | The Apache Software License, Version 2.0 |
| com.google.android.gms:play-services-basement:18.4.0 | Android Software Development Kit License |
| com.google.android.gms:play-services-tasks:18.2.0 | Android Software Development Kit License |
| com.google.android.play:ai-delivery:0.1.1-alpha01 | Play Core Software Development Kit Terms of Service |
| com.google.android.play:asset-delivery:2.3.0 | Play Core Software Development Kit Terms of Service |
| com.google.android.play:core-common:2.0.4 | Play Core Software Development Kit Terms of Service |
| com.google.auto.service:auto-service-annotations:1.0-rc6 | Apache 2.0 |
| com.google.auto.value:auto-value-annotations:1.6.3 | Apache 2.0 |
| com.google.code.findbugs:jsr305:3.0.2 | The Apache Software License, Version 2.0 |
| com.google.code.gson:gson:2.14.0 | Apache-2.0 |
| com.google.dagger:dagger:2.60.1 | Apache 2.0 |
| com.google.dagger:dagger-lint-aar:2.60.1 | Apache 2.0 |
| com.google.dagger:hilt-android:2.60.1 | Apache 2.0 |
| com.google.dagger:hilt-core:2.60.1 | Apache 2.0 |
| com.google.errorprone:error_prone_annotations:2.50.0 | Apache 2.0 |
| com.google.guava:failureaccess:1.0.3 | Apache License, Version 2.0 |
| com.google.guava:guava:33.7.2-android | Apache License, Version 2.0 |
| com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava | The Apache Software License, Version 2.0 |
| com.google.j2objc:j2objc-annotations:3.1 | Apache License, Version 2.0 |
| com.google.zxing:core:3.5.3 | The Apache Software License, Version 2.0 |
| com.googlecode.libphonenumber:libphonenumber:9.0.20 | The Apache Software License, Version 2.0 |
| com.squareup.okio:okio-jvm:3.4.0 | The Apache Software License, Version 2.0 |
| cz.adaptech.tesseract4android:tesseract4android:4.9.0 | **Missing metadata — review required** |
| jakarta.inject:jakarta.inject-api:2.0.1 | The Apache Software License, Version 2.0 |
| javax.inject:javax.inject:1 | **Missing metadata — review required** |
| org.jetbrains.kotlin:kotlin-android-extensions-runtime:1.9.22 | The Apache License, Version 2.0 |
| org.jetbrains.kotlin:kotlin-parcelize-runtime:1.9.22 | The Apache License, Version 2.0 |
| org.jetbrains.kotlin:kotlin-reflect:2.4.0 | Apache-2.0 |
| org.jetbrains.kotlin:kotlin-stdlib:2.4.21 | Apache-2.0 |
| org.jetbrains.kotlin:kotlin-stdlib-jdk7:1.8.0 | The Apache License, Version 2.0 |
| org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.8.0 | The Apache License, Version 2.0 |
| org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0 | Apache-2.0 |
| org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.11.0 | Apache-2.0 |
| org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.11.0 | Apache-2.0 |
| org.jetbrains.kotlinx:kotlinx-serialization-core-jvm:1.9.0 | Apache-2.0 |
| org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:1.9.0 | Apache-2.0 |
| org.jetbrains:annotations:23.0.0 | The Apache Software License, Version 2.0 |
| org.jspecify:jspecify:1.0.1 | The Apache License, Version 2.0 |

The javax.inject 1 gap is supplemented by its exact Maven sources artifact copyright header (Apache-2.0), retained in licenses/javax-inject-1-COPYRIGHT.txt. Full Apache text is retained with the upstream notices. No license here applies to EIDO-owned source.
