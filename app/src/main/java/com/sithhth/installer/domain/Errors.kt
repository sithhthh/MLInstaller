package com.sithhth.installer.domain

/** Base type for every expected failure of the install flow. */
sealed class InstallException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

class NothingToInstallException(root: String) :
    InstallException("No files found in assets/$root")

class WriteFailedException(message: String, cause: Throwable? = null) :
    InstallException(message, cause)

class VerificationException(path: String, expected: Long, actual: Long?) :
    InstallException("Size mismatch for $path: expected $expected, got ${actual ?: "unknown"}")
