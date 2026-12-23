
package module1.handson1.mdoule1handson1

import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val palettes = listOf(
        "#4F46E5" to "#9333EA",   // indigo -> violet
        "#0891B2" to "#2563EB",   // cyan -> blue
        "#F97316" to "#EC4899",   // orange -> pink
        "#059669" to "#0D9488"    // emerald -> teal
    )
    private var paletteIndex = 0
    private var rounded = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val scroll = findViewById<ScrollView>(R.id.mainScroll)
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // ---------- Backgrounds drawn in Kotlin (no drawable files needed) ----------
        findViewById<View>(R.id.header).background =
            gradient("#312E81", "#C026D3", 28f)
        findViewById<View>(R.id.chip).background =
            rounded("#33FFFFFF", "#66FFFFFF", 999f, 1f)
        findViewById<View>(R.id.buttonsCard).background =
            rounded("#FFFFFF", "#E3E8F7", 24f, 1f)
        findViewById<View>(R.id.formCard).background =
            rounded("#FFFFFF", "#E3E8F7", 24f, 1f)
        findViewById<View>(R.id.successCard).background =
            rounded("#ECFDF5", "#6EE7B7", 24f, 1f)

        // Animated gradient header: colors slowly breathe between palettes
        val header = findViewById<View>(R.id.header)
        header.clipToOutline = true
        val headerGradient = gradient("#312E81", "#C026D3", 28f)
        header.background = headerGradient
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 4000
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                val evaluator = ArgbEvaluator()
                val start = evaluator.evaluate(f, Color.parseColor("#312E81"), Color.parseColor("#7C3AED")) as Int
                val end = evaluator.evaluate(f, Color.parseColor("#C026D3"), Color.parseColor("#2563EB")) as Int
                headerGradient.colors = intArrayOf(start, end)
            }
            start()
        }

        // Floating glow orbs inside the header
        val orb1 = findViewById<View>(R.id.orb1)
        val orb2 = findViewById<View>(R.id.orb2)
        orb1.background = rounded("#40FFFFFF", "#40FFFFFF", 999f, 0f)
        orb2.background = rounded("#33FFD6F5", "#33FFD6F5", 999f, 0f)
        ObjectAnimator.ofFloat(orb1, "translationY", 0f, dp(16f)).apply {
            duration = 2600; repeatMode = ObjectAnimator.REVERSE
            repeatCount = ObjectAnimator.INFINITE; start()
        }
        ObjectAnimator.ofFloat(orb2, "translationY", 0f, -dp(12f)).apply {
            duration = 3200; repeatMode = ObjectAnimator.REVERSE
            repeatCount = ObjectAnimator.INFINITE; start()
        }

        // Cards slide up one after another when the screen opens
        listOf(R.id.header, R.id.buttonsCard, R.id.formCard).forEachIndexed { index, id ->
            val card = findViewById<View>(id)
            card.alpha = 0f
            card.translationY = dp(36f)
            card.animate().alpha(1f).translationY(0f)
                .setStartDelay(index * 140L).setDuration(500).start()
        }

        val filledButton = findViewById<Button>(R.id.filledButton)
        val outlineButton = findViewById<Button>(R.id.outlineButton)
        val softButton = findViewById<Button>(R.id.softButton)
        val submitButton = findViewById<Button>(R.id.submitButton)
        val clearButton = findViewById<Button>(R.id.clearButton)
        val statusText = findViewById<TextView>(R.id.statusText)

        fun styleButtons() {
            val (start, end) = palettes[paletteIndex]
            filledButton.background = gradient(start, end, 18f)
            filledButton.setTextColor(Color.WHITE)
            submitButton.background = gradient(start, end, 18f)
            submitButton.setTextColor(Color.WHITE)
            outlineButton.background =
                rounded("#FFFFFF", start, if (rounded) 18f else 6f, 1.5f)
            outlineButton.setTextColor(Color.parseColor(start))
            softButton.background = rounded("#EDE9FE", "#EDE9FE", 18f, 0f)
            softButton.setTextColor(Color.parseColor("#9333EA"))
            clearButton.background = rounded("#EEF2FF", "#EEF2FF", 18f, 0f)
            clearButton.setTextColor(Color.parseColor("#4F46E5"))
            listOf(filledButton, outlineButton, softButton, submitButton, clearButton)
                .forEach { button ->
                    button.backgroundTintList = null
                    button.stateListAnimator = null
                    button.elevation = dp(6f)
                    button.setOnTouchListener { v, event ->
                        when (event.action) {
                            android.view.MotionEvent.ACTION_DOWN ->
                                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start()
                            android.view.MotionEvent.ACTION_UP,
                            android.view.MotionEvent.ACTION_CANCEL ->
                                v.animate().scaleX(1f).scaleY(1f).setDuration(130).start()
                        }
                        false
                    }
                }
        }
        styleButtons()

        filledButton.setOnClickListener {
            paletteIndex = (paletteIndex + 1) % palettes.size
            styleButtons()
            statusText.text = "Gradient changed from Kotlin code 🎨"
        }
        outlineButton.setOnClickListener {
            rounded = !rounded
            styleButtons()
            statusText.text = "Corner radius changed from Kotlin code"
        }
        softButton.setOnClickListener {
            Toast.makeText(this, "Soft button tapped", Toast.LENGTH_SHORT).show()
            statusText.text = "Soft style — same button, different styling"
        }

        // ---------- Validated fields ----------
        val nameInput = findViewById<EditText>(R.id.nameInput)
        val emailInput = findViewById<EditText>(R.id.emailInput)
        val phoneInput = findViewById<EditText>(R.id.phoneInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val nameError = findViewById<TextView>(R.id.nameError)
        val emailError = findViewById<TextView>(R.id.emailError)
        val phoneError = findViewById<TextView>(R.id.phoneError)
        val passwordError = findViewById<TextView>(R.id.passwordError)
        val strengthBar = findViewById<ProgressBar>(R.id.strengthBar)
        strengthBar.progressBackgroundTintList =
            ColorStateList.valueOf(Color.parseColor("#E5E9F5"))

        val fields = listOf(
            Triple(nameInput, nameError, "name"),
            Triple(emailInput, emailError, "email"),
            Triple(phoneInput, phoneError, "phone"),
            Triple(passwordInput, passwordError, "password")
        )

        fields.forEach { (input, error, type) ->
            input.background = inputBackground("#D9DFEE", 1.2f)
            input.setOnFocusChangeListener { _, hasFocus ->
                input.background =
                    inputBackground(if (hasFocus) "#4F46E5" else "#D9DFEE", if (hasFocus) 2f else 1.2f)
                if (!hasFocus && input.text.isNotEmpty()) validate(input, error, type)
            }
            input.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                override fun afterTextChanged(s: Editable?) = Unit
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                    if (type == "password") showPasswordStrength(s.toString(), error, strengthBar)
                }
            })
        }

        val successCard = findViewById<View>(R.id.successCard)
        val successText = findViewById<TextView>(R.id.successText)

        submitButton.setOnClickListener {
            val results = fields.map { (input, error, type) -> validate(input, error, type) }
            if (results.all { it }) {
                successText.text =
                    "Welcome, ${nameInput.text.toString().trim()}!\n" +
                            "Email: ${emailInput.text.toString().trim()}\n" +
                            "Phone: ${phoneInput.text.toString().trim()}\n" +
                            "Password: saved securely (never shown)"
                successCard.visibility = View.VISIBLE
                successCard.alpha = 0f
                successCard.translationY = 40f
                successCard.animate().alpha(1f).translationY(0f).setDuration(350).start()
                scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            } else {
                successCard.visibility = View.GONE
                Toast.makeText(this, "Please fix the highlighted fields", Toast.LENGTH_SHORT).show()
            }
        }

        clearButton.setOnClickListener {
            fields.forEach { (input, error, _) ->
                input.setText("")
                input.background = inputBackground("#D9DFEE", 1.2f)
                error.visibility = View.GONE
            }
            strengthBar.progress = 0
            successCard.visibility = View.GONE
            statusText.text = "Form cleared"
        }
    }

    private fun validate(input: EditText, error: TextView, type: String): Boolean {
        val value = input.text.toString().trim()
        val message: String? = when (type) {
            "name" -> when {
                value.isEmpty() -> "Please enter your name"
                value.length < 3 -> "Name should have at least 3 characters"
                else -> null
            }
            "email" -> when {
                value.isEmpty() -> "Please enter your email address"
                !Patterns.EMAIL_ADDRESS.matcher(value).matches() ->
                    "Enter a valid email, e.g. name@example.com"
                else -> null
            }
            "phone" -> {
                val digits = value.replace(" ", "").removePrefix("+91")
                when {
                    value.isEmpty() -> "Please enter your phone number"
                    !digits.matches(Regex("[6-9]\\d{9}")) -> "Enter a valid 10-digit mobile number"
                    else -> null
                }
            }
            else -> when { // password
                value.isEmpty() -> "Please enter a password"
                value.length < 6 -> "Password must be at least 6 characters"
                else -> null
            }
        }

        return if (message == null) {
            input.background = inputBackground("#22B573", 2f)
            error.text = "Looks good ✓"
            error.setTextColor(Color.parseColor("#159947"))
            error.visibility = View.VISIBLE
            true
        } else {
            input.background = inputBackground("#D92D20", 2f)
            error.text = message
            error.setTextColor(Color.parseColor("#D92D20"))
            error.visibility = View.VISIBLE
            ObjectAnimator.ofFloat(input, "translationX", 0f, -dp(8f), dp(8f), -dp(5f), dp(5f), 0f)
                .setDuration(320).start()
            false
        }
    }

    private fun showPasswordStrength(password: String, label: TextView, bar: ProgressBar) {
        if (password.isEmpty()) {
            bar.progress = 0
            label.text = "Add a number or symbol to make it strong"
            label.setTextColor(Color.parseColor("#7A8499"))
            label.visibility = View.VISIBLE
            return
        }
        val score = listOf(
            password.length >= 6,
            password.length >= 10,
            password.any { it.isDigit() },
            password.any { !it.isLetterOrDigit() }
        ).count { it }
        val (text, color) = when {
            score <= 1 -> "Weak password" to "#D92D20"
            score == 2 -> "Okay password — add a number or symbol" to "#DC8A00"
            else -> "Strong password ✓" to "#159947"
        }
        label.text = text
        label.setTextColor(Color.parseColor(color))
        label.visibility = View.VISIBLE
        ObjectAnimator.ofInt(bar, "progress", bar.progress, score * 25).setDuration(300).start()
        bar.progressTintList = ColorStateList.valueOf(Color.parseColor(color))
    }

    // ---------- Small drawing helpers ----------
    private fun gradient(start: String, end: String, radiusDp: Float) =
        GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor(start), Color.parseColor(end))
        ).apply { cornerRadius = dp(radiusDp) }

    private fun rounded(fill: String, stroke: String, radiusDp: Float, strokeDp: Float) =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp)
            setColor(Color.parseColor(fill))
            if (strokeDp > 0f) setStroke(dp(strokeDp).toInt(), Color.parseColor(stroke))
        }

    private fun inputBackground(stroke: String, strokeDp: Float) =
        rounded("#FBFCFF", stroke, 16f, strokeDp)

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
