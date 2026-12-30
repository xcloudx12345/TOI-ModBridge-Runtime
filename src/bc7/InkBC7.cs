using System;
using System.IO;

// Khronos ARB_texture_compression_bptc, UNORM tables P2, P3, A2, A3a, A3b.
// 16 texels per partition. Low two bits select a subset, bit 2 marks an anchor.
internal static class InkBC7 {
    const string Single = "4000000000000000";
    const string Two =
        "4011001100110015400100010001000541110111011101154001001100110115" +
        "4000000100010015401101110111111540010011011111154000000100110115" +
        "4000000000010015401101111111111540000001011111154000000000010115" +
        "4001011111111115400000001111111540001111111111154000000000001115" +
        "4000100011101115415100010000000040000000500011104151001100010000" +
        "4051000100000000400010005100111040000000500011004111001100110005" +
        "4051000100010000400010005000110041500110011001104051011001101100" +
        "4001011151101000400011115111000041510001100011104051100110011100" +
        "4101010101010105400011110000111541011050010110104011001151001100" +
        "4051110000111100410101015010101041101001011010054101101010100105" +
        "4151001111001110400100115100100040510010010011004051101111011100" +
        "4150100110010110401111001100001541100110100110054000015001100000" +
        "4100115001000000405001110010000040000050011100104000010051100100" +
        "4110110010010015401101101100100541500011100111004051100111000110" +
        "4110110011001005411000110011100541111110100000054001100011100115" +
        "4000111100110015405100111111000040500010111011104100010001110115";
    const string Three =
        "4015001102212226400500116211222140002001621122154226002200110115" +
        "4000000051221126401500110022002640260022111111154011001162112215" +
        "4000000051112226400011115111222640001151222222264012005200120016" +
        "4112015201120116412205220122012640150112112212264015200162002220" +
        "4005001101121126411500116001220040001122512211264026002200221115" +
        "4115011102220226400500016221222140000051012201264000110062502210" +
        "4126052200110000401200125122222641101261522101104000015012611221" +
        "4022110251020026411005102002222640110122016200154000200062112225" +
        "4000000251221226422600220012001540150012002202264120052001600120" +
        "4000115122620000412012016052012041202012560101204011220011620015" +
        "4011116222000015410501012222222640000000612121254022152200221126" +
        "4026001100220015422012610220122541012262222201054000212161212125" +
        "4105010101012226422601110222011540021512000211164000251221122116" +
        "4222051101110226400211125112000641100510011022264000000021522116" +
        "4110051022222226402200110051002640221122512200264000000000002516" +
        "4006000100020005422212220222522641052222222222264115201162012220";

    // Reads at most eight bits, always within the current 128-bit block.
    static int Take(byte[] bytes, int start, ref int bit, int count) {
        int pos = start + (bit >> 3), shift = bit & 7;
        bit += count;
        int v = bytes[pos];
        if (shift + count > 8) v |= bytes[pos+1] << 8;
        return (v >> shift) & ((1 << count) - 1);
    }

    static int Weight(int index, int bits) {
        int max = (1 << bits) - 1;
        return (index * 64 + max / 2) / max;
    }

    static void Block(byte[] data, int start, byte[] result, int dst, int stride,
                      int cols, int rows, int[] endpoints) {
        int tag = data[start];
        if (tag == 0) return; // Reserved block decodes to transparent black.
        int mode = 0;
        while ((tag & (1 << mode)) == 0) mode++;
        int bit = mode + 1;
        // Mode fields in order 0..7 from Table M.
        int subsets = "32321112"[mode] - '0';
        int partition = subsets == 1 ? 0 : Take(data,start,ref bit,mode == 0 ? 4 : 6);
        string map = subsets == 3 ? Three : subsets == 2 ? Two : Single;
        int rotation = mode == 4 || mode == 5 ? Take(data,start,ref bit,2) : 0;
        bool swapIndices = mode == 4 && Take(data,start,ref bit,1) != 0;
        int rgb = "46575775"[mode] - '0', alpha = "00006875"[mode] - '0';
        int primary = "33222242"[mode] - '0', secondary = mode == 4 ? 3 : mode == 5 ? 2 : 0;
        bool hasP = mode == 0 || mode == 1 || mode == 3 || mode == 6 || mode == 7;
        int n = 2 * subsets;
        for (int c=0; c<(alpha == 0 ? 3 : 4); c++)
            for (int e=0; e<n; e++)
                endpoints[e*4+c] = Take(data,start,ref bit,c == 3 ? alpha : rgb);
        int p = 0;
        for (int e=0; e<n; e++) {
            if (hasP && (mode != 1 || (e & 1) == 0)) p = Take(data,start,ref bit,1);
            for (int c=0; c<4; c++) {
                int k = e*4+c, bits = c == 3 ? alpha : rgb;
                if (bits == 0) { endpoints[k] = 255; continue; }
                int v = endpoints[k];
                if (hasP) { v = 2*v+p; bits++; }
                v <<= 8-bits;
                endpoints[k] = v | (v >> bits);
            }
        }
        // Each subset omits the high bit of its anchor's index.
        int secondBit = bit + primary*16 - subsets;
        for (int i=0; i<16; i++) {
            int code = map[partition*16+i] - '0';
            int color = Weight(Take(data,start,ref bit,primary-(code>>2)),primary);
            int opacity = color;
            if (secondary != 0) {
                int w = Weight(Take(data,start,ref secondBit,secondary-(i==0 ? 1 : 0)),secondary);
                if (swapIndices) color = w;
                else opacity = w;
            }
            int x = i & 3, y = i >> 2;
            if (x>=cols || y>=rows) continue;
            int offset = dst + y*stride + 4*x, pair = 8*(code & 3);
            for (int c=0; c<4; c++) {
                int w = c==3 ? opacity : color;
                int channel = rotation==0 ? c : c==3 ? rotation-1 : c==rotation-1 ? 3 : c;
                result[offset+channel] = (byte)(((64-w)*endpoints[pair+c] + w*endpoints[pair+4+c] + 32) >> 6);
            }
        }
    }

    internal static byte[] Decode(byte[] data, int width, int height, int mips) {
        if (width<1 || height<1 || width>16384 || height>16384 || mips<1 || mips>15)
            throw new InvalidDataException("Invalid BC7 dimensions or mip count");
        int encoded=0, decoded=0;
        for (int level=0; level<mips; level++) {
            int w=Math.Max(1,width>>level), h=Math.Max(1,height>>level);
            if (level+1<mips && w==1 && h==1) throw new InvalidDataException("Excess BC7 mip levels");
            encoded += ((w+3)/4)*((h+3)/4)*16;
            decoded += w*h*4;
        }
        if (data==null || data.Length!=encoded) throw new InvalidDataException("BC7 texture size mismatch");
        var output = new byte[decoded];
        var endpoints = new int[24]; // One scratch buffer per texture, no per-block allocation.
        int source=0, dest=0;
        for (int level=0; level<mips; level++) {
            int w=Math.Max(1,width>>level), h=Math.Max(1,height>>level);
            for (int y=0; y<h; y+=4)
                for (int x=0; x<w; x+=4) {
                    Block(data,source,output,dest+4*(y*w+x),4*w,w-x,h-y,endpoints);
                    source+=16;
                }
            dest+=w*h*4;
        }
        return output;
    }
}
