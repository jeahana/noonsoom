# Noonsoom Release R8 / ProGuard Rules

# Enum 이름 기반 DataStore / Room 직렬화 유지 (AnimalCharacter, OverlayEdge, ExerciseType, PursuitPattern)
-keepclassmembers enum com.noonsoom.app.core.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# AndroidX Preferences DataStore (Protobuf Lite 리플렉션 필드 보호)
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Room Entity 및 DAO 보호
-keep class com.noonsoom.app.core.database.**Entity { *; }

# 디버깅 스택 트레이스 가독성 유지
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
