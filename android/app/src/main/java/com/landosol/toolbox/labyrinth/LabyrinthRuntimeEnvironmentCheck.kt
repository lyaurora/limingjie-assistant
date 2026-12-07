package com.landosol.toolbox.labyrinth

/** Actual runtime facts used only for the start-of-run environment check. */
data class LabyrinthRuntimeEnvironment(
    val widthPixels: Int,
    val heightPixels: Int,
    val densityDpi: Int,
    val availableProcessors: Int,
)

/**
 * Minimum supported profile: at least 1280x720 landscape (including 1080p and 20:9 phones such as
 * 2400x1080 / 2800x1260 at any system DPI) with at least four CPU cores.
 */
object LabyrinthRuntimeRequirements {
    const val WIDTH_PIXELS = 1280
    const val HEIGHT_PIXELS = 720
    const val PORTRAIT_WIDTH_PIXELS = 720
    const val PORTRAIT_HEIGHT_PIXELS = 1280
    const val DENSITY_DPI = 320
    const val MINIMUM_PROCESSORS = 4
    const val RECOMMENDED_PROCESSORS = 6
}

/** Human-readable mismatches; empty means the environment is supported. */
fun labyrinthRuntimeEnvironmentViolations(environment: LabyrinthRuntimeEnvironment): List<String> = buildList {
    val landscapeSupported = environment.widthPixels > environment.heightPixels &&
        environment.widthPixels >= LabyrinthRuntimeRequirements.WIDTH_PIXELS &&
        environment.heightPixels >= LabyrinthRuntimeRequirements.HEIGHT_PIXELS
    if (!landscapeSupported) {
        add("分辨率 ${environment.widthPixels}×${environment.heightPixels}，要求横屏且不低于 " +
            "${LabyrinthRuntimeRequirements.WIDTH_PIXELS}×${LabyrinthRuntimeRequirements.HEIGHT_PIXELS}")
    }
    if (environment.availableProcessors < LabyrinthRuntimeRequirements.MINIMUM_PROCESSORS) {
        add("CPU ${environment.availableProcessors} 核，要求至少 ${LabyrinthRuntimeRequirements.MINIMUM_PROCESSORS} 核")
    }
}

/** Non-blocking advice shown in the start log; never changes the environment. */
fun labyrinthRuntimeEnvironmentRecommendation(environment: LabyrinthRuntimeEnvironment): String? =
    if (environment.availableProcessors in LabyrinthRuntimeRequirements.MINIMUM_PROCESSORS until
        LabyrinthRuntimeRequirements.RECOMMENDED_PROCESSORS
    ) {
        "当前 ${environment.availableProcessors} 核，推荐 ${LabyrinthRuntimeRequirements.RECOMMENDED_PROCESSORS} 核以获得完整计算线程预算"
    } else {
        null
    }

fun labyrinthRuntimeEnvironmentBlockedMessage(violations: List<String>): String =
    "运行环境不符合要求，已拒绝启动：" + violations.joinToString("；")

/**
 * Startup-only display check. Accepts any portrait or landscape display with at least 1280x720
 * pixels (regardless of system DPI, since capture and recognition operate in physical/scaled
 * pixels and phones commonly run at 400–600 dpi).
 */
fun labyrinthDisplayRequirementWarning(environment: LabyrinthRuntimeEnvironment): String? {
    val longEdge = maxOf(environment.widthPixels, environment.heightPixels)
    val shortEdge = minOf(environment.widthPixels, environment.heightPixels)
    if (longEdge >= LabyrinthRuntimeRequirements.WIDTH_PIXELS &&
        shortEdge >= LabyrinthRuntimeRequirements.HEIGHT_PIXELS
    ) {
        return null
    }
    return "当前分辨率 ${environment.widthPixels}×${environment.heightPixels} 过低，要求不低于 1280×720"
}
