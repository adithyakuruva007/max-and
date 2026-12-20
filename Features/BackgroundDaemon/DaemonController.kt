package com.inspiredandroid.max

interface DaemonController {
    fun start()
    fun stop()
}

expect fun createDaemonController(): DaemonController
