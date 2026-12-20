package com.inspiredandroid.max

// For desktop, a common way is to use a system property.
// This can be set, for example, in the JVM arguments when running in debug mode: -Dmax.debug=true
actual val isDebugBuild: Boolean = System.getProperty("max.debug", "false").toBoolean()
