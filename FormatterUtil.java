
package 電卓;

import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * 数値の表示形式を整えるクラス
 */
public class FormatterUtil {

    /**
     * 数値を画面表示用の文字列に変換する
     *
     * @param v 表示する数値
     * @param maxDigits 最大表示桁数
     * @return 表示用文字列
     */
    public static String formatForDisplay(
            BigDecimal v, int maxDigits) {

        // 小数点以下の不要な0を取り除く
        String value = v.stripTrailingZeros().toPlainString();

        // 符号と小数点を除いた数字の桁数を数える
        int digits = value.replace("-", "")
                          .replace(".", "")
                          .length();

        // 最大桁数以内なら通常表示
        if (digits <= maxDigits) {
            return value;
        }

        // 最大桁数を超えた場合は指数表示
        DecimalFormat df = new DecimalFormat("0.0000000E0");

        return df.format(v).replace("E", "e");
    }
}
