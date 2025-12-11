package com.codefun.pixelart.ui.login

import android.content.Intent
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentLoginBinding
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.safeOnClick
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.common.api.ApiException
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment: BaseFragment<FragmentLoginBinding, LoginViewModel>() {
    override val viewModel: LoginViewModel by lazy {
        ViewModelProvider(this)[LoginViewModel::class.java]
    }

    private lateinit var googleSignInClient: GoogleSignInClient
    private val GOOGLE_SIGN_IN_REQUEST = 1912

    override fun initView() {
        super.initView()
        binding.tvNext.setColorGradient("#FFFFFF", "#FFFFFF")
        binding.tvNext.drawShadow(false)
        binding.tvNext.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        binding.tvNext.isTextAllCaps(true)
        binding.tvNext.text = getString(R.string.sign_in)

        binding.tvGoogle.setColorGradient("#FFFFFF", "#FFFFFF")
        binding.tvGoogle.drawShadow(false)
        binding.tvGoogle.isTextAllCaps(true)
        binding.tvGoogle.text = getString(R.string.google)
//        initGoogleSignInClient()

        binding.tvTitle.setColorGradient("#FFFFC7","#FE9D5B")
        binding.tvTitle.text = context?.getString(R.string.sign_in)

        binding.btnSignIn.safeOnClick {
            LogUtils.e("====> userName " + binding.edtUserName.text.toString())
            LogUtils.e("====> passWord " + binding.edtPassWord.text.toString())
//            if (isVerifySuccess()) {
//                viewModel.login(
//                    userName = binding.edtUserName.text.toString(),
//                    password = binding.edtPassWord.text.toString()
//                )
//            }
            navigateToLibraryScreen()
        }

        binding.btnGoogle.safeOnClick {
            val signInIntent = googleSignInClient.signInIntent
            startActivityForResult(signInIntent, GOOGLE_SIGN_IN_REQUEST)
        }

    }

    private fun isVerifySuccess(): Boolean {
        return true
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.loginFlow.onEach { loginData ->
//            AppPreferences.accessToken = loginData?.accessToken
            AppPreferences.user = loginData?.user
            AppPreferences.userId = loginData?.user?.id.toString()
//            AppPreferences.accessToken = loginData?.accessToken
            LogUtils.e("====> accessToken ${loginData?.accessToken}")
            LogUtils.e("====> account ${loginData?.user}")
            navigateToLibraryScreen()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == GOOGLE_SIGN_IN_REQUEST) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                LogUtils.e("====> account $account")
                val idToken = account.idToken
                val email = account.email
                val name = account.displayName

                // Gửi vào ViewModel xử lý (call server login/register)
                account.idToken?.let { token ->
                    viewModel.loginWithGoogle(token)
                }

            } catch (e: ApiException) {
                e.printStackTrace()
                LogUtils.e("====> ApiException $e")
                showMessage("Google sign-in failed: ${e.statusCode}")
            }
        }
    }

//    private fun initGoogleSignInClient() {
//        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//            .requestIdToken(getString(R.string.default_web_client_id)) // lấy từ Google Cloud
//            .requestEmail()
//            .build()
//
//        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
//    }

    private fun navigateToLibraryScreen() {
        viewLifecycleOwner.lifecycleScope.launch {
            MainEventDispatcher.dispatchEvent(MainEvent.InitLibraryScreen)
        }
    }

}