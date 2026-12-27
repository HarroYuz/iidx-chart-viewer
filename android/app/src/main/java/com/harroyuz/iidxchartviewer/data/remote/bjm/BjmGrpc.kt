package com.harroyuz.iidxchartviewer.data.remote.bjm

import java.nio.charset.StandardCharsets

/** Binary unary gRPC/gRPC-Web transport. An empty protobuf still requires a frame. */
internal object BjmGrpc {
    fun emptyRequest(): ByteArray = ByteArray(5)

    fun isNative(contentType: String): Boolean =
        contentType.substringBefore(';').trim().lowercase() in setOf("application/grpc", "application/grpc+proto")

    fun unaryPayload(
        body: ByteArray,
        contentType: String,
        headerStatus: String?,
        nativeTrailerStatus: String?,
    ): ByteArray {
        var explicitSuccess = false
        fun checkStatus(status: String) {
            if (status.trim().toIntOrNull() != 0) throw BjmException("BJM gRPC 状态异常")
            explicitSuccess = true
        }
        headerStatus?.let(::checkStatus)
        nativeTrailerStatus?.let(::checkStatus)
        var position = 0
        var payload: ByteArray? = null
        var sawTrailer = false
        while (position < body.size) {
            if (body.size - position < 5 || sawTrailer) throw BjmException("BJM gRPC 返回帧不完整")
            val flags = body[position].toInt() and 0xff
            var size = 0L
            for (i in 1..4) size = (size shl 8) or (body[position + i].toLong() and 0xff)
            position += 5
            if (size > body.size - position) throw BjmException("BJM gRPC 返回帧不完整")
            val end = position + size.toInt()
            when (flags) {
                0 -> {
                    if (payload != null) throw BjmException("BJM gRPC 返回重复数据帧")
                    payload = body.copyOfRange(position, end)
                }
                0x80 -> {
                    sawTrailer = true
                    val statuses = body.copyOfRange(position, end).toString(StandardCharsets.US_ASCII)
                        .lineSequence().filter { it.substringBefore(':').trim().equals("grpc-status", true) }
                        .map { it.substringAfter(':', "") }.toList()
                    if (statuses.size != 1) throw BjmException("BJM gRPC trailer 状态缺失")
                    checkStatus(statuses.single())
                }
                else -> throw BjmException("BJM gRPC 返回不支持的帧类型")
            }
            position = end
        }
        val message = payload ?: throw BjmException("BJM gRPC 返回缺少数据帧")
        // Native HTTP/2 trailers may not be exposed by a proxy. Only accept a
        // complete, nonempty unary native message if no explicit status was exposed.
        if (!explicitSuccess && (!isNative(contentType) || sawTrailer || message.isEmpty())) {
            throw BjmException("BJM gRPC 返回缺少成功状态")
        }
        return message
    }
}
