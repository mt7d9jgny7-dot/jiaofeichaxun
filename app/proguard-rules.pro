# ==========================================
# Apache POI (读取 .xls) 防混淆完整规则
# ==========================================
-dontwarn org.apache.poi.**
-dontwarn java.awt.**
-dontwarn org.osgi.framework.**
-dontwarn org.apache.logging.log4j.**
-dontwarn org.apache.commons.logging.**

# 1. 彻底保留 POI 的所有类（禁止混淆、禁止优化、禁止裁剪）
-keep class org.apache.poi.** { *; }
-keep interface org.apache.poi.** { *; }
-keep enum org.apache.poi.** { *; }

# 2. 保留 POI 底层依赖的日志框架和 Commons 库
-keep class org.apache.commons.logging.** { *; }
-keep class org.apache.logging.log4j.** { *; }

# 3. 保留反射相关的核心类
-keep class java.lang.reflect.** { *; }
-dontwarn java.lang.reflect.**

# 4. 保留 R.drawable 字段，保证背景图反射枚举正常
-keep class **.R$drawable { *; }
-keepclassmembers class **.R$* {
    public static <fields>;
}

# ==========================================
# Room 数据库防混淆
# ==========================================
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# ==========================================
# 其他必要保留（防止你自己的代码报错）
# ==========================================
# 保留数据实体类（Room Entity）
-keep class com.example.a666.data.entity.** { *; }