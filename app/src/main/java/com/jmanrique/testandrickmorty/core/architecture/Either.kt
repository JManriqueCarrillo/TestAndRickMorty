package com.jmanrique.testandrickmorty.core.architecture

/**
 * Represents a value of one of two possible types (a disjoint union).
 * Instances of [Either] are either an instance of [Left] or [Right].
 * FP Convention: [Left] is used for failure and [Right] is used for success.
 *
 * @see Left
 * @see Right
 */
sealed class Either<out L, out R> {
    /** * Represents the left side of [Either] class which by convention is a "Failure". */
    data class Left<out L>(val a: L) : Either<L, Nothing>()

    /** * Represents the right side of [Either] class which by convention is a "Success". */
    data class Right<out R>(val b: R) : Either<Nothing, R>()

    /**
     * Returns true if this is a Right, false otherwise.
     * @see Right
     */
    val isRight get() = this is Right<R>

    /**
     * Returns true if this is a Left, false otherwise.
     * @see Left
     */
    val isLeft get() = this is Left<L>

    /**
     * Creates a Left type.
     * @see Left
     */
    fun <L> left(a: L) = Left(a)

    /**
     * Creates a Right type.
     * @see Right
     */
    fun <R> right(b: R) = Right(b)

    /**
     * Applies fnL if this is a Left or fnR if this is a Right.
     * @see Left
     * @see Right
     */
    inline fun <T> fold(fnL: (L) -> T, fnR: (R) -> T): T =
        when (this) {
            is Left -> fnL(a)
            is Right -> fnR(b)
        }
}

/**
 * Transforms the Right value using [fnR].
 */
inline fun <L, R, R2> Either<L, R>.map(fnR: (R) -> R2): Either<L, R2> =
    when (this) {
        is Either.Left -> this
        is Either.Right -> Either.Right(fnR(b))
    }

/**
 * Transforms the Left value using [fnL].
 */
inline fun <L, R, L2> Either<L, R>.mapLeft(fnL: (L) -> L2): Either<L2, R> =
    when (this) {
        is Either.Left -> Either.Left(fnL(a))
        is Either.Right -> this
    }

/**
 * Transforms the Right value using [fnR] and flattens the result.
 */
inline fun <L, R, R2> Either<L, R>.flatMap(fnR: (R) -> Either<L, R2>): Either<L, R2> =
    when (this) {
        is Either.Left -> this
        is Either.Right -> fnR(b)
    }

/**
 * Composable of the [Either.fold] function.
 */
inline fun <L, R> Either<L, R>.onFailure(fn: (failure: L) -> Unit): Either<L, R> =
    this.apply { if (this is Either.Left) fn(a) }

/**
 * Composable of the [Either.fold] function.
 */
inline fun <L, R> Either<L, R>.onSuccess(fn: (success: R) -> Unit): Either<L, R> =
    this.apply { if (this is Either.Right) fn(b) }
