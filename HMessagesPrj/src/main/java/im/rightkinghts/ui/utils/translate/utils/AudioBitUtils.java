package im.rightkinghts.ui.utils.translate.utils;

/**
 *
 */
public class AudioBitUtils {
    public static boolean isEmpty(CharSequence text) {
        if (text == null || text.length() == 0) {
            return true;
        }

        return false;
    }

    public static byte[] GetBytes(short shortValue, boolean bigEnding) {
        byte[] byteArray = new byte[2];

        if (bigEnding) {
            byteArray[1] = (byte) (shortValue & 0x00ff);
            shortValue >>= 8;
            byteArray[0] = (byte) (shortValue & 0x00ff);
        } else {
            byteArray[0] = (byte) (shortValue & 0x00ff);
            shortValue >>= 8;
            byteArray[1] = (byte) (shortValue & 0x00ff);
        }

        return byteArray;
    }

    public static short GetShort(byte firstByte, byte secondByte, boolean bigEnding) {
        short shortValue = 0;

        if (bigEnding) {
            shortValue |= (firstByte & 0x00ff);
            shortValue <<= 8;
            shortValue |= (secondByte & 0x00ff);
        } else {
            shortValue |= (secondByte & 0x00ff);
            shortValue <<= 8;
            shortValue |= (firstByte & 0x00ff);
        }

        return shortValue;
    }

    public static short GetInt(byte firstByte, byte secondByte, byte thirdByte, byte fourthByte,
                               boolean bigEnding) {
        short shortValue = 0;

        if (bigEnding) {
            shortValue |= (firstByte <<= 8 * 3);
            shortValue |= (secondByte <<= 8 * 2);
            shortValue |= (thirdByte <<= 8 * 1);
            shortValue |= (fourthByte <<= 8 * 0);
        } else {
            shortValue |= (firstByte <<= 8 * 0);
            shortValue |= (secondByte <<= 8 * 1);
            shortValue |= (thirdByte <<= 8 * 2);
            shortValue |= (fourthByte <<= 8 * 3);
        }

        return shortValue;
    }

    public static byte[] AverageShortByteArray(byte firstShortHighByte, byte firstShortLowByte,
                                               byte secondShortHighByte, byte secondShortLowByte, boolean bigEnding) {
        short firstShort = AudioBitUtils.GetShort(firstShortHighByte, firstShortLowByte, bigEnding);
        short secondShort = AudioBitUtils.GetShort(secondShortHighByte, secondShortLowByte, bigEnding);
        return AudioBitUtils.GetBytes((short) (firstShort / 2 + secondShort / 2), bigEnding);
    }
}
