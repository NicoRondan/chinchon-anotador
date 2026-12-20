# Reglas de R8 para el anotador de Chinchón.
#
# El estado de la partida se guarda como JSON con kotlinx.serialization
# (clases @Serializable del módulo :core). La librería ya trae sus reglas
# "consumer"; las de abajo las refuerzan para las clases del modelo.

-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations, AnnotationDefault
-dontnote kotlinx.serialization.**

# Serializadores generados ($$serializer) y sus Companion.
-keep,includedescriptorclasses class app.chinchon.anotador.core.**$$serializer { *; }
-keepclassmembers class app.chinchon.anotador.core.** {
    *** Companion;
}
-keepclasseswithmembers class app.chinchon.anotador.core.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Los enums se serializan por nombre (@SerialName): conservar sus constantes.
-keepclassmembers enum app.chinchon.anotador.core.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
