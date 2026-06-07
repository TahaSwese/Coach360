package com.example.coach360.ui.body

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.Tajawal
import com.example.coach360.ui.components.BluePrimary
import com.example.coach360.ui.components.V0Background
import com.example.coach360.ui.components.V0TextDark
import com.example.coach360.ui.components.getMuscleCenter
import com.example.coach360.ui.components.openMuscleDetails
import com.example.coach360.ui.components.setNodeColor
import io.github.sceneview.math.Position
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.frameToContent
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberView
import kotlin.math.sqrt
import io.github.sceneview.utils.worldToScreen
class BodyActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        setContent {
            AppTextLayout {
                BodyScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
            }
        }
    }
}

val muscleRegionMapping = mapOf(
    "chest"       to Pair("الصدر (Chest)", "chest"),
    "bie_tri_l"   to Pair("(Biecep & Tricep) باي وتراي", "bie_tri"),
    "bie_tri_r"   to Pair("(Biecep & Tricep) باي وتراي", "bie_tri"),
    "forearm_l"   to Pair("الساعد (Forearms)", "forearms"),
    "forearm_r"   to Pair("الساعد (Forearms)", "forearms"),
    "shoulder_l"  to Pair("الكتف (Shoulders)", "shoulders"),
    "shoulder_r"  to Pair("الكتف (Shoulders)", "shoulders"),
    "traps"       to Pair("الترابيس والرقبة (Traps-Neck)", "traps"),
    "core"        to Pair("البطن والخواصر (Core)", "core"),
    "frontlegs"   to Pair("الفخذ الأمامي (Front Legs)", "frontlegs"),
    "upperback"   to Pair("الظهر العلوي (Upper Back)", "upperback"),
    "lowerback"   to Pair("الظهر السفلي (Lower Back)", "lowerback"),
    "glutes"      to Pair("(Glutes) الجلوتس", "glutes"),
    "hamstrings"  to Pair("الفخذ الخلفي (Hamstrings)", "hamstrings"),
    "calves"     to Pair("عضلة السمانة (Calves)", "calves"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedNodeName by remember { mutableStateOf<String?>(null) }
    var selectedNodeRef   by remember { mutableStateOf<Node?>(null) }
    val loadedModelNodeRef = remember { mutableStateOf<ModelNode?>(null) }
    var desiredRadius by remember { mutableFloatStateOf(1.0f) }
    var isNavigating by remember { mutableStateOf(false) }

    // camera target trackers
    var cameraTargetPosition by remember { mutableStateOf<Position?>(null) }
    var cameraTargetLookAt by remember { mutableStateOf<Position?>(null) }

    val engine            = rememberEngine()
    val view              = rememberView(engine)
    val modelLoader       = rememberModelLoader(engine)
    val cameraNode        = rememberCameraNode(engine)

    // Declared at the top level of the screen so it is accessible to all helpers
    val nodeMap = remember { mutableStateMapOf<String, Node>() }

    // Configured to start at the fallback home camera position and center target
    val cameraManipulator = key(desiredRadius) {
        rememberCameraManipulator(
            orbitHomePosition = Position(0f, 0.1f, desiredRadius),
            targetPosition = Position(0f, 0.1f, 0f)
        )
    }

    // Helper declared here AFTER cameraNode, nodeMap, and view are fully declared
    val selectMuscle = { nodeName: String ->
        val clickedNode = nodeMap[nodeName]
        if (clickedNode != null) {
            // Reset all highlights on the body to their default color first
            nodeMap.values.forEach { setNodeColor(it, defaultColor = true) }

            // Select and highlight the tapped muscle
            selectedNodeName = nodeName
            selectedNodeRef = clickedNode
            setNodeColor(clickedNode, defaultColor = false)

            // Highlight the symmetrical counterpart if it is a bilateral arm/shoulder
            val counterpartName = when (nodeName) {
                "shoulder_l" -> "shoulder_r"
                "shoulder_r" -> "shoulder_l"
                "bie_tri_l"  -> "bie_tri_r"
                "bie_tri_r"  -> "bie_tri_l"
                "forearm_l"  -> "forearm_r"
                "forearm_r"  -> "forearm_l"
                else -> null
            }
            counterpartName?.let { name ->
                nodeMap[name]?.let { setNodeColor(it, defaultColor = false) }
            }

            // Zoom-in targeting directly at the real center of the selected muscle
            val center = getMuscleCenter(clickedNode)
            val currentPos = cameraNode.position

            // Exclusive front/back sets to determine camera flipping
            val strictFrontMuscles = setOf("chest", "core", "frontlegs")
            val strictBackMuscles = setOf("upperback", "lowerback", "glutes", "hamstrings", "calves")

            // Adjust camera Z reference ONLY for strict front/back exclusive muscles
            var adjustedCamZ = currentPos.z
            if (strictBackMuscles.contains(nodeName) && adjustedCamZ > 0f) {
                adjustedCamZ = -adjustedCamZ
            } else if (strictFrontMuscles.contains(nodeName) && adjustedCamZ < 0f) {
                adjustedCamZ = -adjustedCamZ
            }

            // If camera is at dead center, add a tiny offset so it orbits around the side instead of cutting through the model
            var adjustedCamX = currentPos.x
            if (adjustedCamX == 0f) {
                adjustedCamX = 0.05f
            }

            val dx = adjustedCamX - center.x
            val dy = currentPos.y - center.y
            val dz = adjustedCamZ - center.z
            val len = sqrt((dx * dx + dy * dy + dz * dz).toDouble()).toFloat()

            if (len > 0f) {
                val zoomDist = 0.8f
                val targetXPos = center.x + (dx / len) * zoomDist
                val targetYPos = center.y + (dy / len) * zoomDist
                val targetZPos = center.z + (dz / len) * zoomDist

                cameraTargetPosition = Position(targetXPos, targetYPos, targetZPos)
                cameraTargetLookAt = Position(center.x, center.y, center.z)
            }
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var isSceneActive by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
                isSceneActive = false // Destroys the 3D canvas

                // Reset all selection state back to initial neutral state
                selectedNodeRef?.let { setNodeColor(it, defaultColor = true) }
                selectedNodeName = null
                selectedNodeRef = null
                cameraTargetPosition = null
                cameraTargetLookAt = null
            } else if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isSceneActive = true // Re-creates 3D canvas fresh
                isNavigating = false // Unfreeze the camera when returning to this screen
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "3D Body",
                onBack = onBack,
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        //AI WORKOUT PLANNER BUTTON
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .border(width = 2.dp, color = ThemeColors.TextPrimary, shape = RoundedCornerShape(8.dp))
                                .background(Color(0xFFE3F2FD), shape = RoundedCornerShape(8.dp))
                                .clickable {
                                    @Suppress("AssignedValueIsNeverRead")
                                    isNavigating = true // Lock camera rendering
                                    val intent = Intent(context, AiWorkoutPlannerActivity::class.java)
                                    context.startActivity(intent)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = "AI Planner",
                                tint = Color(0xFF1976D2),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        //FAVORITES BUTTON
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(44.dp)
                                .border(width = 2.dp, color = ThemeColors.TextPrimary, shape = RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFCDD2), shape = RoundedCornerShape(8.dp))
                                .clickable {
                                    @Suppress("AssignedValueIsNeverRead")
                                    isNavigating = true // Lock camera rendering
                                    context.startActivity(Intent(context, FavoritesActivity::class.java))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Favorites",
                                tint = Color.Red,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            )
        },
        containerColor = V0Background
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF4C515B), Color(0xFF1E2126)), // Dark studio gray radial gradient
                        center = Offset.Unspecified,
                        radius = Float.POSITIVE_INFINITY
                    )
                )
        ) {

            if (isSceneActive) {
                SceneView(
                    modifier = Modifier.fillMaxSize(),
                    engine = engine,
                    view = view,
                    modelLoader = modelLoader,
                    cameraNode = cameraNode,
                    cameraManipulator = if (selectedNodeName == null) cameraManipulator else null,
                    isOpaque = false, // Enables background transparency inside Filament
                    surfaceType = SurfaceType.TextureSurface, // Blends 3D graphics smoothly on top of your gradient
                    onTouchEvent = { event, _ ->
                        // Block multitouch gestures (zoom and pan) but allow single-touch (orbit rotation)
                        event.pointerCount > 1
                    },
                    onFrame = { _ ->
                        if (!isNavigating) {
                            val targetPos = cameraTargetPosition
                            val targetLook = cameraTargetLookAt

                            if (targetPos != null && targetLook != null) {
                                // 1. Slower cinematic Zoom-In animation
                                val lerpSpeed = 0.04f
                                val currentPos = cameraNode.position

                                val smoothX = currentPos.x + (targetPos.x - currentPos.x) * lerpSpeed
                                val smoothY = currentPos.y + (targetPos.y - currentPos.y) * lerpSpeed
                                val smoothZ = currentPos.z + (targetPos.z - currentPos.z) * lerpSpeed

                                cameraNode.position = Position(smoothX, smoothY, smoothZ)
                                cameraNode.lookAt(targetWorldPosition = targetLook)
                            } else {
                                // 2. Clamped 3D Spherical Orbit Lock (Zero zoom, zero warping)
                                val targetCenter = Position(0f, 0.1f, 0f)
                                val currentPos = cameraNode.position

                                val dx = currentPos.x - targetCenter.x
                                val rawDy = currentPos.y - targetCenter.y
                                val dz = currentPos.z - targetCenter.z

                                val minCameraY = -0.40f
                                val minVerticalOffset = minCameraY - targetCenter.y  // = -0.50f

                                val targetX: Float
                                val targetY: Float
                                val targetZ: Float

                                if (rawDy <= minVerticalOffset) {
                                    // Floor is hit — lock Y and expand XZ outward to preserve sphere radius
                                    val xzRadius = sqrt(
                                        maxOf(0f, desiredRadius * desiredRadius - minVerticalOffset * minVerticalOffset)
                                    )
                                    val xzLen = sqrt((dx * dx + dz * dz).toDouble()).toFloat()
                                    targetY = minCameraY
                                    if (xzLen > 0f) {
                                        targetX = targetCenter.x + (dx / xzLen) * xzRadius
                                        targetZ = targetCenter.z + (dz / xzLen) * xzRadius
                                    } else {
                                        targetX = targetCenter.x + xzRadius
                                        targetZ = targetCenter.z
                                    }
                                } else {
                                    // Normal spherical orbit
                                    val len3D = sqrt((dx * dx + rawDy * rawDy + dz * dz).toDouble()).toFloat()
                                    if (len3D > 0f) {
                                        targetX = targetCenter.x + (dx / len3D) * desiredRadius
                                        targetY = targetCenter.y + (rawDy / len3D) * desiredRadius
                                        targetZ = targetCenter.z + (dz / len3D) * desiredRadius
                                    } else {
                                        targetX = currentPos.x
                                        targetY = currentPos.y
                                        targetZ = currentPos.z
                                    }
                                }

                                val lerpSpeed = 0.04f
                                val smoothX = currentPos.x + (targetX - currentPos.x) * lerpSpeed
                                val smoothY = currentPos.y + (targetY - currentPos.y) * lerpSpeed
                                val smoothZ = currentPos.z + (targetZ - currentPos.z) * lerpSpeed

                                // Hard-clamp Y as a last-resort safety net only
                                cameraNode.position = Position(smoothX, maxOf(smoothY, minCameraY), smoothZ)
                                cameraNode.lookAt(targetWorldPosition = targetCenter)
                            }
                        }
                    },
                    onGestureListener = rememberOnGestureListener(
                        onSingleTapConfirmed = { e, _ ->

                            // 1. Block taps if a muscle is already selected (must click Reset first)
                            if (selectedNodeName != null) {
                                return@rememberOnGestureListener
                            }

                            // Symmetrical tap groupings
                            val frontMuscles = setOf("chest", "core", "frontlegs", "bie_tri_l", "bie_tri_r", "forearm_l", "forearm_r", "shoulder_l", "shoulder_r", "traps")
                            val backMuscles = setOf("upperback", "lowerback", "glutes", "hamstrings", "calves", "bie_tri_l", "bie_tri_r", "forearm_l", "forearm_r", "shoulder_l", "shoulder_r", "traps")

                            val isLookingAtFront = cameraNode.position.z >= 0f
                            val maxClickRadiusSq = 250f * 250f

                            // Filter nodes, checking distance using the automated bounding box center
                            val candidates = nodeMap.values.filter { child ->
                                val name = child.name ?: ""
                                val isCorrectSide = if (isLookingAtFront) frontMuscles.contains(name) else backMuscles.contains(name)
                                if (!isCorrectSide) return@filter false

                                val trueCenter = getMuscleCenter(child)
                                val screenPos = view.worldToScreen(trueCenter)
                                if (screenPos != null) {
                                    val dx = screenPos.x - e.x
                                    val dy = screenPos.y - e.y
                                    (dx * dx + dy * dy) < maxClickRadiusSq
                                } else {
                                    false
                                }
                            }

                            // Select the muscle that is physically closest to your finger on the screen
                            val clickedNode = candidates.minByOrNull { child ->
                                val centerPos = getMuscleCenter(child)
                                val screenPos = view.worldToScreen(centerPos)
                                if (screenPos != null) {
                                    val dx = screenPos.x - e.x
                                    val dy = screenPos.y - e.y
                                    (dx * dx + dy * dy) // 2D screen distance squared
                                } else {
                                    Float.MAX_VALUE
                                }
                            }

                            if (clickedNode != null) {
                                val nodeName = clickedNode.name
                                if (nodeName != null && muscleRegionMapping.containsKey(nodeName)) {
                                    selectMuscle(nodeName)
                                }
                            } else {
                                Log.ERROR
                            }
                        }
                    )
                ) {
                    // Procedural white cylinder pedestal he is standing on (highly optimized)
                    CylinderNode(
                        radius = 0.55f,
                        height = 0.03f,
                        position = Position(x = 0f, y = -0.51f, z = 0f),
                        materialInstance = materialLoader.createColorInstance(
                            color = Color.White,
                            roughness = 0.4f,
                            metallic = 0.0f
                        )
                    )

                    rememberModelInstance(modelLoader, "model/human_body.glb")?.let { instance ->
                        ModelNode(
                            modelInstance = instance,
                            scaleToUnits  = 1.0f,
                            apply = {
                                // Keep parent hittable so the tap events can be safely triggered
                                isHittable = true
                                isTouchable = true

                                fun setupNode(node: Node) {
                                    val nodeName = node.name
                                    if (nodeName != null && muscleRegionMapping.containsKey(nodeName)) {
                                        node.isHittable = true
                                        node.isTouchable = true
                                        nodeMap[nodeName] = node
                                    }
                                    node.childNodes.forEach { setupNode(it) }
                                }

                                childNodes.forEach { setupNode(it) }

                                loadedModelNodeRef.value = this

                                // Let SceneView automatically frame the model to perfectly fit the viewport
                                cameraNode.frameToContent(this)

                                // Capture the raw zoom level calculated by SceneView
                                val currentPos = cameraNode.position
                                val targetCenter = Position(0f, 0.1f, 0f)
                                val dx = currentPos.x - targetCenter.x
                                val dy = currentPos.y - targetCenter.y
                                val dz = currentPos.z - targetCenter.z
                                val rawRadius = sqrt((dx * dx + dy * dy + dz * dz).toDouble()).toFloat()

                                desiredRadius = rawRadius * 1.05f

                                // Instantly position the camera at this adjusted zoom level on load to avoid any jump
                                if (rawRadius > 0f) {
                                    val scaleFactor = desiredRadius / rawRadius
                                    cameraNode.position = Position(
                                        targetCenter.x + dx * scaleFactor,
                                        targetCenter.y + dy * scaleFactor,
                                        targetCenter.z + dz * scaleFactor
                                    )
                                    cameraNode.lookAt(targetWorldPosition = targetCenter)
                                }
                            }
                        )
                    }
                }
            }
            else {
                // Temporary static placeholder while 3D is safely sleeping in the background
                Box(modifier = Modifier.fillMaxSize().background(ThemeColors.Background))
            }

            // State to toggle the scrollable list dropdown
            var showMuscleList by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                // 1. Modernized FAB
                FloatingActionButton(
                    onClick = { showMuscleList = true },
                    containerColor = Color.White.copy(alpha = 0.95f),
                    contentColor = Color(0xFF111827), // Dark, sleek icon color
                    shape = RoundedCornerShape(14.dp), // Softer corners
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier.size(50.dp) // Slightly larger for better touch target
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Show Muscle List",
                        modifier = Modifier.size(26.dp)
                    )
                }

                val dropdownItems = listOf(
                    "chest"      to "الصدر (Chest)",
                    "bie_tri_l"  to "الباي والتراي (Biceps & Triceps)",
                    "forearm_l"  to "الساعد (Forearms)",
                    "shoulder_l" to "الكتف (Shoulders)",
                    "traps"      to "الترابيس والرقبة (Traps-Neck)",
                    "core"       to "البطن والخواصر (Core)",
                    "frontlegs"  to "الفخذ الأمامي (Front Legs)",
                    "upperback"  to "الظهر العلوي (Upper Back)",
                    "lowerback"  to "الظهر السفلي (Lower Back)",
                    "glutes"     to "الجلوتس (Glutes)",
                    "hamstrings" to "الفخذ الخلفي (Hamstrings)",
                    "calves"     to "عضلة السمانة (Calves)"
                )

                // 2. Wrap in MaterialTheme to safely force deeply rounded corners on the Dropdown
                MaterialTheme(
                    shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp))
                ) {
                    DropdownMenu(
                        expanded = showMuscleList,
                        onDismissRequest = { showMuscleList = false },
                        modifier = Modifier
                            .width(260.dp) // Wider for a premium look
                            .heightIn(max = 450.dp) // Allow more visible items
                            .background(ThemeColors.Surface)
                    ) {
                        // --- Menu Items ---
                        dropdownItems.forEachIndexed { index, (nodeName, displayName) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = displayName,
                                        fontFamily = Tajawal,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = V0TextDark,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                onClick = {
                                    showMuscleList = false
                                    selectMuscle(nodeName)
                                },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                            )

                            // Add a subtle divider between items (but not after the very last one)
                            if (index < dropdownItems.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = Color(0xFFCDCDCD),
                                    thickness = 1.dp
                                )
                            }
                        }
                    }
                }
            }

            // Reset overlay
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedNodeName != null) {
                    Button(
                        onClick = {
                            nodeMap.values.forEach { setNodeColor(it, defaultColor = true) }
                            selectedNodeName = null
                            selectedNodeRef  = null
                            cameraTargetPosition = null
                            cameraTargetLookAt = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("Reset Model", fontFamily = Tajawal, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Sliding muscle card
            AnimatedVisibility(
                visible = selectedNodeName != null,
                enter = slideInVertically(initialOffsetY = { it }),
                exit  = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            ) {
                // Cache the last selected values so they stay visible during the exit animation
                var lastDisplayName by remember { mutableStateOf("") }
                var lastTargetMuscleId by remember { mutableStateOf("") }

                val mapping = muscleRegionMapping[selectedNodeName]
                if (mapping != null) {
                    lastDisplayName = mapping.first
                    lastTargetMuscleId = mapping.second
                }

                Card(
                    modifier  = Modifier.fillMaxWidth().padding(16.dp),
                    shape     = RoundedCornerShape(24.dp),
                    colors    = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text       = lastDisplayName,
                            fontSize   = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Tajawal,
                            color      = V0TextDark
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (lastTargetMuscleId.isNotEmpty()) {
                                    isNavigating = true // Lock camera rendering so it stays completely still

                                    // Open the muscle details activity
                                    openMuscleDetails(context, lastTargetMuscleId)

                                    // Reset active selection states immediately to begin exit transitions
                                    selectedNodeRef?.let { setNodeColor(it, defaultColor = true) }
                                    selectedNodeName = null
                                    selectedNodeRef  = null
                                    cameraTargetPosition = null
                                    cameraTargetLookAt = null
                                }
                            },
                            colors  = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            shape   = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(
                                text       = "Show Exercise",
                                fontSize   = 16.sp,
                                fontFamily = Tajawal,
                                fontWeight = FontWeight.Bold,
                                color      = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}