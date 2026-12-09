plugins {
    id("nms-module-plugin")
}

description = "v26_R4"

nmsModule {
    craftbukkitVersion.set("26.4.build.+")
    javaVersion.set(JavaVersion.VERSION_25)
    layerFrom.set(":nms:modern:v26_R3")
}

dependencies {
    paperweight.paperDevBundle(nmsModule.craftbukkitVersion.get())
}
