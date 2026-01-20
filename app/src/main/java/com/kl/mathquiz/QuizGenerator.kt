package com.kl.mathquiz

import android.os.Parcelable
import kotlin.random.Random
import kotlinx.parcelize.Parcelize
import kotlin.math.abs

@Parcelize
class QuizGenerator (private val range: Int,
    private var leftNum: Int = 0,
    private var rightNum: Int = 0,
    private var sign: Char = ' ',
    private var answer: Float = 0.0f,

) : Parcelable {

    private var operationSign = hashMapOf(
        0 to '+',
        1 to '-',
        2 to '*',
        3 to '/'
    )

    private val delta: Float = 0.001f

    private fun generateNum(): Int{
        return Random.Default.nextInt(-1*this.range, this.range)
    }

    private fun generateOperator(): Char{
        val n = Random.Default.nextInt(0, 4)
        return operationSign.getOrDefault(n, '+')
    }

    fun createQuestion(): String{
        leftNum = generateNum()
        rightNum = generateNum()
        sign = generateOperator()
        answer = calculateAnswer()

        return "$leftNum $sign $rightNum"
    }

    fun compareAnswer(input: Float): Boolean{
        return abs(answer - input) < this.delta
    }

    private fun calculateAnswer(): Float{
        return when(sign) {
            '+' -> (leftNum + rightNum).toFloat()
            '-' -> (leftNum - rightNum).toFloat()
            '*' -> {
                rightNum %= 10
                (leftNum * rightNum).toFloat()
            }
            '/' -> {
                rightNum = (rightNum % 10) + 1
                leftNum.toFloat() / rightNum
            }

            else -> throw IllegalArgumentException("Unknown Operation Sign")
        }
    }
}