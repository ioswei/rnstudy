/*
 * Copyright 2007 ZXing authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.sobot.chat.widget.zxing.qrcode.decoder;

import com.sobot.chat.widget.zxing.FormatException;
import com.sobot.chat.widget.zxing.common.BitMatrix;

/**
 * @author Sean Owen
 */
public class BitMatrixParserUtil {

    public static boolean isMasked(DataMask dataMask, int i, int j) {
        if (dataMask == DataMask.DATA_MASK_000) {
            return ((i + j) & 0x01) == 0;
        } else if (dataMask == DataMask.DATA_MASK_001) {
            return (i & 0x01) == 0;
        } else if (dataMask == DataMask.DATA_MASK_010) {
            return j % 3 == 0;
        } else if (dataMask == DataMask.DATA_MASK_011) {
            return (i + j) % 3 == 0;
        } else if (dataMask == DataMask.DATA_MASK_100) {
            return (((i / 2) + (j / 3)) & 0x01) == 0;
        } else if (dataMask == DataMask.DATA_MASK_101) {
            return (i * j) % 6 == 0;
        } else if (dataMask == DataMask.DATA_MASK_110) {
            return ((i * j) % 6) < 3;
        } else if (dataMask == DataMask.DATA_MASK_111) {
            return ((i + j + ((i * j) % 3)) & 0x01) == 0;
        } else {
            return false;
        }
    }

    /**
     * <p>Implementations of this method reverse the data masking process applied to a QR Code and
     * make its bits ready to read.</p>
     *
     * @param bits      representation of QR Code bits
     * @param dimension dimension of QR Code, represented by bits, being unmasked
     */
    public static void unmaskBitMatrix(DataMask dataMask, BitMatrix bits, int dimension) {
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                if (BitMatrixParserUtil.isMasked(dataMask, i, j)) {
                    bits.flip(j, i);
                }
            }
        }
    }

}
