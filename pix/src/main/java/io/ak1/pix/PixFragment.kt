package io.ak1.pix

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import io.ak1.pix.databinding.ControlsLayoutBinding
import io.ak1.pix.databinding.FragmentPixBinding
import io.ak1.pix.databinding.PermissionsLayoutBinding
import io.ak1.pix.helpers.CameraXManager
import io.ak1.pix.helpers.PixBus
import io.ak1.pix.helpers.PixEventCallback
import io.ak1.pix.helpers.color
import io.ak1.pix.helpers.hide
import io.ak1.pix.helpers.hideStatusBar
import io.ak1.pix.helpers.permissionsFilter
import io.ak1.pix.helpers.setDrawableIconForFlash
import io.ak1.pix.helpers.setUpMargins
import io.ak1.pix.helpers.setupClickControls
import io.ak1.pix.helpers.setupScreen
import io.ak1.pix.helpers.show
import io.ak1.pix.models.Options
import io.ak1.pix.models.PixViewModel
import io.ak1.pix.utility.ARG_PARAM_PIX
import io.ak1.pix.utility.ARG_PARAM_PIX_KEY
import io.ak1.pix.utility.PixBindings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */

class PixFragment(private val resultCallback: ((PixEventCallback.Results) -> Unit)? = null) :
    Fragment() {

    private val model: PixViewModel by viewModels()
    private var _binding: PixBindings? = null
    private val binding get() = _binding!!

    private var permReqLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions.all {
                    it.value
                }) {
                binding.permissionsLayout.permissionsLayout.hide()
                initialise(requireActivity())
            } else {
                binding.permissionsLayout.permissionsLayout.show()
            }
        }

    private var cameraXManager: CameraXManager? = null
    private lateinit var options: Options
    private var scope = CoroutineScope(Dispatchers.IO)
    private var colorPrimaryDark = 0

    override fun onResume() {
        super.onResume()
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                requireActivity().hideStatusBar()
            } catch (e: IllegalStateException) {
                e.message?.let { Log.e("PixFragment", it) }
            }
        }, 200)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        options = arguments?.getParcelable(ARG_PARAM_PIX) ?: Options()
        requireActivity().let {
            it.setupScreen()
            it.actionBar?.hide()
            colorPrimaryDark = it.color(R.color.primary_color_pix)
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ) = run {
        val fragmentPixBinding = FragmentPixBinding.inflate(inflater, container, false)
        _binding = PixBindings(
            fragmentPixBinding,
            PermissionsLayoutBinding.bind(fragmentPixBinding.root),
            ControlsLayoutBinding.bind(fragmentPixBinding.root)
        )
        fragmentPixBinding.root
    }


    @InternalCoroutinesApi
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().setup()
    }

    private fun FragmentActivity.setup() {
        setUpMargins(binding)
        permissions()
        reSetup(this)
        //in case of resetting the options in an live fragment
        setFragmentResultListener(ARG_PARAM_PIX_KEY) { _, bundle ->
            val options1: Options? = bundle.getParcelable(ARG_PARAM_PIX)
            options1?.let {
                this@PixFragment.options.preSelectedUrls.apply {
                    clear()
                    addAll(it.preSelectedUrls)
                }
            }
            permReqLauncher.permissionsFilter(this) {}
        }
    }

    private fun permissions() {
        binding.permissionsLayout.permissionButton.setOnClickListener {
            permReqLauncher.permissionsFilter(requireActivity()) {
                initialise(requireActivity())
            }
        }
    }

    private fun reSetup(context: FragmentActivity) {
        permReqLauncher.permissionsFilter(context) {
            initialise(context)
        }
    }


    private fun initialise(context: FragmentActivity) {
        binding.permissionsLayout.permissionsLayout.hide()
        cameraXManager = CameraXManager(binding.fragmentPix.viewFinder, context, options).also {
            it.startCamera()
        }
        observeSelectionList()
        setupControls()
        backPressController()

    }

    override fun onDestroyView() {
        super.onDestroyView()
        model.callResults.removeObservers(requireActivity())
    }

    private fun observeSelectionList() {
        model.setOptions(options)
        model.callResults.observe(requireActivity()) { event ->
            event?.getContentIfNotHandledOrReturnNull()?.let { set ->
                options.preSelectedUrls.clear()
                val results = set.map { it.contentUrl }
                resultCallback?.invoke(PixEventCallback.Results(results))
                PixBus.returnObjects(
                    event = PixEventCallback.Results(
                        results,
                        PixEventCallback.Status.SUCCESS
                    )
                )
            }
        }
    }

    private fun backPressController() {
        CoroutineScope(Dispatchers.Main).launch {
            PixBus.on(this) {
                model.returnObjects()
            }
        }
    }

    private fun setupControls() {
        binding.setupClickControls(cameraXManager, options) { uri ->
            scope.cancel(CancellationException("canceled intentionally"))
            model.returnObjects(uri)
            return@setupClickControls
        }
    }

    private fun CameraXManager.startCamera() {
        setUpCamera(binding)
        binding.controlsLayout.flashButton.show()
        binding.setDrawableIconForFlash(options)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}