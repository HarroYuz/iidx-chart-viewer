package com.harroyuz.iidxchartviewer.data.remote.bjm

import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class BjmGrpcTest {
    private val message = byteArrayOf(10, 6, 8, 42, 24, 3, 56, 60)
    private val data = frame(0, message)
    private val ok = frame(128, "grpc-status: 0\r\n".toByteArray())

    private fun frame(flags: Int, bytes: ByteArray): ByteArray =
        ByteBuffer.allocate(5 + bytes.size).put(flags.toByte()).putInt(bytes.size).put(bytes).array()

    @Test fun emptyProtobufHasFiveByteFrame() {
        assertArrayEquals(byteArrayOf(0, 0, 0, 0, 0), BjmGrpc.emptyRequest())
    }
    @Test fun nativeAndWebDecodeSameScores() {
        val native = IidxScoreProto.decodeGrpcWeb(data, "application/grpc")
        val web = IidxScoreProto.decodeGrpcWeb(data + ok, "application/grpc-web+proto")
        assertEquals(native, web)
        assertEquals(42, native.scores.single().musicId)
        assertEquals(60, native.scores.single().exScore)
    }
    @Test fun nativeSuccessMayComeFromHttp2Trailers() {
        assertArrayEquals(message, BjmGrpc.unaryPayload(data, "application/grpc+proto", null, "0"))
    }
    @Test fun grpcErrorsNeverOverwriteScores() {
        for (status in listOf("7", "13", "16", "invalid")) {
            assertThrows(BjmException::class.java) { BjmGrpc.unaryPayload(data, "application/grpc", status, null) }
            assertThrows(BjmException::class.java) { BjmGrpc.unaryPayload(data, "application/grpc", null, status) }
            assertThrows(BjmException::class.java) { BjmGrpc.unaryPayload(data + frame(128, "grpc-status: $status\r\n".toByteArray()), "application/grpc-web+proto", null, null) }
        }
    }
    @Test fun incompleteAndAmbiguousResponsesAreRejected() {
        for (body in listOf(byteArrayOf(), data.copyOf(data.size - 1), data + data, frame(1, message), byteArrayOf(0, -1, -1, -1, -1), data + ok + data, ok)) {
            assertThrows(BjmException::class.java) { BjmGrpc.unaryPayload(body, "application/grpc", null, null) }
        }
        assertThrows(BjmException::class.java) { BjmGrpc.unaryPayload(data, "application/grpc-web+proto", null, null) }
        assertThrows(BjmException::class.java) { BjmGrpc.unaryPayload(frame(0, byteArrayOf()), "application/grpc", null, null) }
    }
    @Test fun explicitEmptySuccessfulResponseRemainsValid() {
        assertTrue(IidxScoreProto.decodeGrpcWeb(frame(0, byteArrayOf()) + ok, "application/grpc-web+proto").scores.isEmpty())
    }
}
