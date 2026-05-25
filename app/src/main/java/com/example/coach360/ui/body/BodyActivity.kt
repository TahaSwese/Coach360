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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.Tajawal
import com.example.coach360.ui.components.BluePrimary
import com.example.coach360.ui.components.V0TextDark
import io.github.sceneview.math.Position
import io.github.sceneview.SceneView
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
import io.github.sceneview.utils.worldToScreen
import kotlin.math.sqrt

class BodyActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        setContent {
            MaterialTheme {
                BodyScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
            }
        }
    }
}

val muscleRegionMapping = mapOf(
    "chest"       to Pair("الصدر (Chest)", "chest"),
    "biceps_l"    to Pair("البايسبس (Biceps L)", "biceps"),
    "biceps_r"    to Pair("البايسبس (Biceps R)", "biceps"),
    "triceps_l"   to Pair("الترايسيبس (Triceps L)", "triceps"),
    "triceps_r"   to Pair("الترايسيبس (Triceps R)", "triceps"),
    "forearm_l"   to Pair("الساعد (Forearms L)", "forearms"),
    "forearm_r"   to Pair("الساعد (Forearms R)", "forearms"),
    "shoulder_l"  to Pair("الكتف (Shoulders L)", "shoulders"),
    "shoulder_r"  to Pair("الكتف (Shoulders R)", "shoulders"),
    "traps"       to Pair("الترابيس والرقبة (Traps-Neck)", "traps"),
    "core"        to Pair("البطن والخواصر (Core)", "core"),
    "frontleg_l"  to Pair("الفخذ الأمامي (Front Legs L)", "frontlegs"),
    "frontleg_r"  to Pair("الفخذ الأمامي (Front Legs R)", "frontlegs"),
    "upperback"   to Pair("الظهر العلوي (Upper Back)", "upperback"),
    "lowerback"   to Pair("الظهر السفلي (Lower Back)", "lowerback"),
    "glutes"      to Pair("Glutes", "glutes"),
    "hamstring_l" to Pair("الفخذ الخلفي (Hamstrings L)", "hamstrings"),
    "hamstring_r" to Pair("الفخذ الخلفي (Hamstrings R)", "hamstrings"),
    "calves_l"    to Pair("عضلة السمانة (Calves L)", "calves"),
    "calves_r"    to Pair("عضلة السمانة (Calves R)", "calves")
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

    // Configured to start at the fallback home camera position and center target
    val cameraManipulator = rememberCameraManipulator(
        orbitHomePosition = Position(0f, 0.1f, desiredRadius),
        targetPosition = Position(0f, 0.1f, 0f)
    )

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
                    IconButton(onClick = {
                        @Suppress("AssignedValueIsNeverRead")
                        isNavigating = true // Lock camera rendering so it stays completely still
                        context.startActivity(Intent(context, FavoritesActivity::class.java))
                    }) {
                        Icon(
                            Icons.Default.FavoriteBorder,
                            contentDescription = "Favorites",
                            tint = Color(0xFFE57373)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
        ) {

            val nodeMap = remember { mutableStateMapOf<String, Node>() }
            if (isSceneActive) {
                SceneView(
                    modifier = Modifier.fillMaxSize(),
                    engine = engine,
                    view = view,
                    modelLoader = modelLoader,
                    cameraNode = cameraNode,
                    cameraManipulator = if (selectedNodeName == null) cameraManipulator else null,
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
                                val lerpSpeed = 0.04f // Reduced from 0.12f for a slower transition
                                val currentPos = cameraNode.position

                                val smoothX =
                                    currentPos.x + (targetPos.x - currentPos.x) * lerpSpeed
                                val smoothY =
                                    currentPos.y + (targetPos.y - currentPos.y) * lerpSpeed
                                val smoothZ =
                                    currentPos.z + (targetPos.z - currentPos.z) * lerpSpeed

                                cameraNode.position = Position(smoothX, smoothY, smoothZ)
                                cameraNode.lookAt(targetWorldPosition = targetLook)
                            } else {
                                // 2. Slower cinematic Zoom-Out & Horizontal Orbit Lock
                                val targetCenter = Position(0f, 0.1f, 0f)
                                val currentPos = cameraNode.position

                                val dx = currentPos.x - targetCenter.x
                                val dz = currentPos.z - targetCenter.z

                                val lenHorizontal = sqrt((dx * dx + dz * dz).toDouble()).toFloat()
                                if (lenHorizontal > 0f) {
                                    val targetX =
                                        targetCenter.x + (dx / lenHorizontal) * desiredRadius
                                    val targetZ =
                                        targetCenter.z + (dz / lenHorizontal) * desiredRadius

                                    // Smoothly ease back to the full body orbit at the exact same slow speed (0.04f)
                                    val lerpSpeed = 0.04f
                                    val smoothX =
                                        currentPos.x + (targetX - currentPos.x) * lerpSpeed
                                    val smoothY =
                                        currentPos.y + (targetCenter.y - currentPos.y) * lerpSpeed
                                    val smoothZ =
                                        currentPos.z + (targetZ - currentPos.z) * lerpSpeed

                                    cameraNode.position = Position(smoothX, smoothY, smoothZ)
                                    cameraNode.lookAt(targetWorldPosition = targetCenter)
                                }
                            }
                        }
                    },
                    onGestureListener = rememberOnGestureListener(
                        onSingleTapConfirmed = { e, tappedNode ->
                            Log.d("Body3DDebug", "TAP EVENT TRIGGERED! Raw tappedNode name: '${tappedNode?.name}'")

                            // 1. Block taps if a muscle is already selected (must click Reset first)
                            if (selectedNodeName != null) {
                                Log.d("Body3DDebug", "Tap ignored: A muscle is already active. Reset first.")
                                return@rememberOnGestureListener
                            }

                            // 2. Gather candidates
                            val candidates = nodeMap.values.filter { child ->
                                val screenPos = view.worldToScreen(child.worldPosition)
                                if (screenPos != null) {
                                    val dx = screenPos.x - e.x
                                    val dy = screenPos.y - e.y
                                    val dist = sqrt((dx * dx + dy * dy).toDouble())
                                    dist < 120.0 // Extremely precise target boundary
                                } else {
                                    false
                                }
                            }

                            // 2. Select the front-most muscle closest to the camera
                            val clickedNode = candidates.minByOrNull { child ->
                                val childPos = child.worldPosition
                                val camPos = cameraNode.worldPosition
                                val dx = childPos.x - camPos.x
                                val dy = childPos.y - camPos.y
                                val dz = childPos.z - camPos.z
                                (dx * dx) + (dy * dy) + (dz * dz)
                            }

                            if (clickedNode != null) {
                                val nodeName = clickedNode.name
                                if (nodeName != null && muscleRegionMapping.containsKey(nodeName)) {
                                    Log.d("Body3DDebug", "Target muscle matched successfully: '$nodeName'")

                                    // Deselect previous highlight
                                    selectedNodeRef?.let { prev -> setNodeColor(prev, defaultColor = true) }

                                    // Select and highlight new muscle
                                    selectedNodeName = nodeName
                                    selectedNodeRef = clickedNode
                                    setNodeColor(clickedNode, defaultColor = false)

                                    // Set target positions based on your current camera angle (prevents flipping to front)
                                    val center = clickedNode.worldPosition
                                    val currentPos = cameraNode.position
                                    val dx = currentPos.x - center.x
                                    val dy = currentPos.y - center.y
                                    val dz = currentPos.z - center.z
                                    val len = sqrt((dx * dx + dy * dy + dz * dz).toDouble()).toFloat()

                                    if (len > 0f) {
                                        val zoomDist = 0.6f
                                        val targetX = center.x + (dx / len) * zoomDist
                                        val targetY = center.y + (dy / len) * zoomDist
                                        val targetZ = center.z + (dz / len) * zoomDist

                                        cameraTargetPosition = Position(targetX, targetY, targetZ)
                                        cameraTargetLookAt = Position(center.x, center.y, center.z)
                                    }
                                }
                            } else {
                                Log.d("Body3DDebug", "Tap did not hit near any registered muscle.")
                            }
                        }
                    )
                ) {
                    rememberModelInstance(modelLoader, "model/human_body.glb")?.let { instance ->
                        ModelNode(
                            modelInstance = instance,
                            scaleToUnits  = 1.0f,
                            apply = {
                                // ✅ Keep parent hittable so the tap events can be safely triggered
                                isHittable = true
                                isTouchable = true
                                Log.d("Body3DDebug", "GLB model instance loaded. Setting up hierarchy...")

                                fun setupNode(node: Node) {
                                    val nodeName = node.name
                                    if (nodeName != null && muscleRegionMapping.containsKey(nodeName)) {
                                        node.isHittable = true
                                        node.isTouchable = true
                                        nodeMap[nodeName] = node
                                        Log.d("Body3DDebug", "Registered hit-test muscle node: '${nodeName}', isTouchable = ${node.isTouchable}")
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

                                // Zoom out a tiny bit (1.08f multiplier).
                                // Increase this slightly (e.g., 1.12f) to zoom out more, or decrease it (e.g., 1.04f) to bring it closer.
                                desiredRadius = rawRadius * 1.08f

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
                                Log.d("Body3DDebug", "Adjusted radius to: $desiredRadius (raw: $rawRadius)")
                            }
                        )
                    }
                }
            }
            else {
                // Temporary static placeholder while 3D is safely sleeping in the background
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)))
            }

            // Reset / hint overlay
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedNodeName != null) {
                    Button(
                        onClick = {
                            selectedNodeRef?.let { setNodeColor(it, defaultColor = true) }
                            selectedNodeName = null
                            selectedNodeRef  = null
                            cameraTargetPosition = null
                            cameraTargetLookAt = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Text("إعادة ضبط العرض", fontFamily = Tajawal, fontWeight = FontWeight.Bold)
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
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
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
                                text       = "عرض التمارين لهذه العضلة",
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

private fun setNodeColor(node: Node, defaultColor: Boolean) {
    try {
        val rcm      = node.engine.renderableManager
        val instance = rcm.getInstance(node.entity)
        if (instance == 0) return

        val r: Float
        val g: Float
        val b: Float
        if (defaultColor) {
            r = 0.8f; g = 0.8f; b = 0.8f
        } else {
            r = 0.94f; g = 0.33f; b = 0.31f
        }

        val count = rcm.getPrimitiveCount(instance)
        for (i in 0 until count) {
            val mat = rcm.getMaterialInstanceAt(instance, i)
            mat.setParameter(
                "baseColorFactor",
                com.google.android.filament.Colors.RgbaType.SRGB,
                r, g, b, 1.0f
            )
        }
    } catch (e: Exception) {
        Log.e("Body3DDebug", "setNodeColor failed: ${e.message}")
    }
}

fun openMuscleDetails(context: android.content.Context, muscleId: String) {
    val intent = Intent(context, MuscleDetailActivity::class.java)
    intent.putExtra("MUSCLE_ID", muscleId)
    context.startActivity(intent)
}