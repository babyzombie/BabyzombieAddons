stonecutter.active("26.2")

// 26.3 起渲染层搬到 RenderPearl（com.mojang.renderpearl.*），包路径整体改名。
// 用全局字符串替换统一改 import / 全限定名，避免在几十个文件里堆 //? if。
// 替换是双向的：26.2 构建时会把 renderpearl 路径还原成 blaze3d。
stonecutter.parameters {
    replacements.string(current.parsed >= "26.3") {
        replace("com.mojang.blaze3d.textures", "com.mojang.renderpearl.api.textures")
        replace("com.mojang.blaze3d.buffers", "com.mojang.renderpearl.api.buffers")
        replace("com.mojang.blaze3d.GpuFormat", "com.mojang.renderpearl.api.GpuFormat")
        replace("com.mojang.blaze3d.PrimitiveTopology", "com.mojang.renderpearl.api.pipeline.PrimitiveTopology")
        replace("com.mojang.blaze3d.IndexType", "com.mojang.renderpearl.api.pipeline.IndexType")
        replace("com.mojang.blaze3d.platform.CompareOp", "com.mojang.renderpearl.api.pipeline.CompareOp")
        replace("com.mojang.blaze3d.pipeline.DepthStencilState", "com.mojang.renderpearl.api.pipeline.DepthStencilState")
        replace("com.mojang.blaze3d.pipeline.ColorTargetState", "com.mojang.renderpearl.api.pipeline.ColorTargetState")
        replace("com.mojang.blaze3d.pipeline.RenderPipeline", "com.mojang.renderpearl.api.pipeline.RenderPipeline")
        replace("com.mojang.blaze3d.pipeline.BindGroupLayout", "com.mojang.renderpearl.api.pipeline.BindGroupLayout")
        replace("com.mojang.blaze3d.shaders.UniformType", "com.mojang.renderpearl.api.pipeline.UniformType")
        replace("com.mojang.blaze3d.systems.RenderPass", "com.mojang.renderpearl.api.commands.RenderPass")
        replace("com.mojang.blaze3d.systems.CommandEncoder", "com.mojang.renderpearl.api.commands.CommandEncoder")
        replace("com.mojang.blaze3d.systems.GpuDevice", "com.mojang.renderpearl.api.device.GpuDevice")
        // 26.3 的若干重命名
        replace("InputConstants.Type.KEYSYM", "InputConstants.Type.KEYBOARD")
        replace("net.minecraft.world.entity.monster.EnderMan", "net.minecraft.world.entity.monster.Enderman")
        replace("EnderMan", "Enderman")
        // mixin 的 target 描述符是斜杠形式，包迁移需要单独来一遍
        replace("com/mojang/blaze3d/textures/", "com/mojang/renderpearl/api/textures/")
        replace("com/mojang/blaze3d/buffers/", "com/mojang/renderpearl/api/buffers/")
        replace("com/mojang/blaze3d/pipeline/RenderPipeline", "com/mojang/renderpearl/api/pipeline/RenderPipeline")
        replace("com/mojang/blaze3d/pipeline/BindGroupLayout", "com/mojang/renderpearl/api/pipeline/BindGroupLayout")
        replace("com/mojang/blaze3d/pipeline/DepthStencilState", "com/mojang/renderpearl/api/pipeline/DepthStencilState")
        replace("com/mojang/blaze3d/systems/RenderPass", "com/mojang/renderpearl/api/commands/RenderPass")
        replace("com/mojang/blaze3d/systems/CommandEncoder", "com/mojang/renderpearl/api/commands/CommandEncoder")
        replace("com/mojang/blaze3d/systems/GpuDevice", "com/mojang/renderpearl/api/device/GpuDevice")
        replace("com/mojang/blaze3d/shaders/UniformType", "com/mojang/renderpearl/api/pipeline/UniformType")
        replace("com/mojang/blaze3d/GpuFormat", "com/mojang/renderpearl/api/GpuFormat")
        replace("com/mojang/blaze3d/PrimitiveTopology", "com/mojang/renderpearl/api/pipeline/PrimitiveTopology")
        replace("com/mojang/blaze3d/platform/CompareOp", "com/mojang/renderpearl/api/pipeline/CompareOp")
        replace(".useDepth", ".hasDepth()")
        // 26.3 的 RenderPass 需要编译后的 pipeline
        replace(".setPipeline(pipeline)", ".setPipeline(RenderSystem.getCompiledPipeline(pipeline))")
        // 26.3 的 Util.getPlatform() 被移除，打开链接改用 Blaze3D.openUri
        replace("Util.getPlatform().openUri(", "Blaze3D.openUri(")
        replace("import net.minecraft.util.Util;", "import com.mojang.blaze3d.Blaze3D;\nimport net.minecraft.util.Util;")
        // VertexFormat 搬到 renderpearl；源码里是 wildcard import，补一行显式 import
        replace(
            "import com.mojang.blaze3d.vertex.*;",
            "import com.mojang.blaze3d.vertex.*;\nimport com.mojang.renderpearl.api.vertex.VertexFormat;"
        )
    }

    // 类名 DynamicUniforms -> DynamicGpuData，但方法名 getDynamicUniforms() 不变，
    // 所以用正则排除 get 前缀，避免误改调用点
    replacements.regex(current.parsed >= "26.3") {
        replace(
            "(?<!get)DynamicUniforms", "DynamicGpuData",
            "DynamicGpuData", "DynamicUniforms"
        )
    }
}

// 注意：在多项目构建里，根目录 `gradlew build` 会对所有子项目执行 build，
// 因此 `gradlew build` 会同时构建 26.3（当前还编译不过）。
// 只构建某个版本：gradlew :26.2:build
