package com.desfire.ev1.util;

/**
 * CMAC implementation according to NIST 800-38B.
 * 
 * @author Daniel Andrade
 */
public class CMAC {

    private final static byte Rb64 = 0x1B;
    private final static byte Rb128 = (byte) 0x87;

    public enum Type {
        TKTDES,
        AES
    }

    /**
     * Calculate the CMAC of <code>data</code>.
     * 
     * @param type  Defines the block size and cipher to use.
     * @param key   the secret key
     * @param data  the data
     * @return      the CMAC
     */
    public static byte[] get(Type type, byte[] key, byte[] data) {
        byte[] zeros = null;

        switch (type) {
        case TKTDES:
            zeros = new byte[8];
            break;
        case AES:
            zeros = new byte[16];
            break;
        default:
            assert false : type;
        }

        return get(type, key, data, zeros);
    }

    // same as above but with external IV as argument
    public static byte[] get(Type type, byte[] key, byte[] data, byte[] aesIv) {
        int blockSize = -1;
        byte rb = -1;
        byte[] nistL = null;

        switch (type) {
        case TKTDES:
            blockSize = 8;
            rb = Rb64;
            byte[] zeros8 = new byte[blockSize];
            nistL = TripleDES.encrypt(zeros8, key, zeros8);
            break;
        case AES:
            blockSize = 16;
            rb = Rb128;
            byte[] zeros16 = new byte[blockSize];
            nistL = AES.encrypt(zeros16, key, zeros16);
            break;
        default:
            assert false : type;
        }

        byte[] nistK1 = getSubK1(nistL, blockSize, rb);
        byte[] nistK2 = getSubK2(nistK1, blockSize, rb);

        return getCMAC(key, nistK1, nistK2, data, aesIv, blockSize, type);
    }

    // size is the block size in bytes
    private static byte[] getCMAC(byte[] k, byte[] k1, byte[] k2, byte[] block, byte[] eIv, int size, Type type) {
        byte[] newBlock = block;
        if (block.length == 0) {
            newBlock = new byte[size];
            newBlock[0] = (byte) 0x80;
        }
        if (block.length % size != 0) {
            int index = block.length;
            newBlock = new byte[block.length - block.length % size + size];
            System.arraycopy(block, 0, newBlock, 0, block.length);
            newBlock[index] = (byte) 0x80;
        }

        if (block.length != 0 && block.length % size == 0) {
            // complete block: K1
            for (int i = newBlock.length - size; i < newBlock.length; i++)
                newBlock[i] ^= k1[i - newBlock.length + size];

        } else {
            // incomplete block: K2
            for (int i = newBlock.length - size; i < newBlock.length; i++)
                newBlock[i] ^= k2[i - newBlock.length + size];
        }

        byte[] formattedMessage = null;
        switch (type) {
        case TKTDES:
            formattedMessage = TripleDES.encrypt(eIv, k, newBlock);
            break;
        case AES:
            formattedMessage = AES.encrypt(eIv, k, newBlock);
            break;
        default:
            assert false : type;
        }

        byte[] result = new byte[size];
        System.arraycopy(formattedMessage, formattedMessage.length - size, result, 0, size);

        return result;
    }

    private static byte[] getSubK1(byte[] L, int size, byte rb) {
        return getK(L, size, rb);
    }

    private static byte[] getSubK2(byte[] k1, int size, byte rb) {
        return getK(k1, size, rb);
    }

    private static byte[] getK(byte[] L, int size, byte rb) {
        byte[] k = new byte[size];

        boolean msb = ((L[0] & 0x80) == 0x80);

        for (int i = 0; i < L.length - 1; i++) {
            k[i] = (byte) (L[i] << 1);
            if ((L[i + 1] & 0x80) == 0x80) {
                k[i] = (byte) (k[i] | 0x01);
            }
        }

        k[L.length - 1] = (byte) (L[L.length - 1] << 1);

        if (msb) {
            k[L.length - 1] = (byte) (k[L.length - 1] ^ rb);
        }

        return k;
    }
}