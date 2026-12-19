package quebec.virtualite.unirider.bluetooth.impl.wheels

// FIXME-3 Cleanup when Inmotion is done
object Tester
{
    fun intFromBytes(bytes: ByteArray, starting: Int): Int
    {
        if (bytes.size >= starting + 4)
        {
            return (((((((bytes[starting + 3].toInt() and 255)) shl 8) or (bytes[starting + 2].toInt() and 255)) shl 8) or (bytes[starting + 1].toInt() and 255)) shl 8) or (bytes[starting].toInt() and 255)
        }
        return 0
    }
}
