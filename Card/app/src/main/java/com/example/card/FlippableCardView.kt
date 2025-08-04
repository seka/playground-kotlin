package com.example.card

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout

class FlippableCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private lateinit var frontView: View
    private lateinit var backView: View
    private var isShowingFront = true
    private var isAnimating = false

    init {
        setupViews()
        setupClickListener()
    }

    private fun setupViews() {
        val inflater = LayoutInflater.from(context)
        
        frontView = inflater.inflate(R.layout.card_front, this, false)
        backView = inflater.inflate(R.layout.card_back, this, false)
        
        addView(frontView)
        addView(backView)
        
        backView.visibility = View.GONE
        backView.rotationY = -90f
        
        val cameraDistance = 8000 * resources.displayMetrics.density
        frontView.cameraDistance = cameraDistance
        backView.cameraDistance = cameraDistance
    }

    private fun setupClickListener() {
        setOnClickListener {
            if (isAnimating) {
                return@setOnClickListener
            }
            if (isShowingFront) {
                flipFrontCard()
            } else {
                flipBackCard()
            }
        }
    }

    private fun flipFrontCard() {
        isAnimating = true
        
        val outAnimator = ObjectAnimator.ofFloat(frontView, "rotationY", 0f, 90f)
        outAnimator.duration = 600
        outAnimator.interpolator = AccelerateDecelerateInterpolator()
        
        outAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                frontView.visibility = View.GONE
                backView.visibility = View.VISIBLE
                
                val inAnimator = ObjectAnimator.ofFloat(backView, "rotationY", -90f, 0f)
                inAnimator.duration = 600
                inAnimator.interpolator = AccelerateDecelerateInterpolator()
                
                inAnimator.addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        isShowingFront = false
                        isAnimating = false
                    }
                })
                
                inAnimator.start()
            }
        })
        
        outAnimator.start()
    }

    private fun flipBackCard() {
        isAnimating = true

        val outAnimator = ObjectAnimator.ofFloat(backView, "rotationY", 0f, -90f)
        outAnimator.duration = 600
        outAnimator.interpolator = AccelerateDecelerateInterpolator()

        outAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                backView.visibility = View.GONE
                frontView.visibility = View.VISIBLE
                
                val inAnimator = ObjectAnimator.ofFloat(frontView, "rotationY", 90f, 0f)
                inAnimator.duration = 600
                inAnimator.interpolator = AccelerateDecelerateInterpolator()
                
                inAnimator.addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        isShowingFront = true
                        isAnimating = false
                    }
                })
                
                inAnimator.start()
            }
        })

        outAnimator.start()
    }
}