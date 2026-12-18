
package 電卓;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 電卓の計算処理と入力状態を管理するクラス
 */
public class CalculatorModel {

    /** 左辺の値 */
    private BigDecimal leftOperand;

    /** 入力中の数値 */
    private StringBuilder currentInput = new StringBuilder();

    /** 保留中の演算子 */
    private Operator pendingOp;

    /** 現在の入力状態 */
    private InputState state = InputState.READY;

    /** 入力できる最大桁数 */
    private int maxDigits = 8;

    /**
     * 数字を入力する
     *
     * @param ch 入力する数字
     * @return 入力できた場合はtrue
     */
    public boolean appendDigit(char ch) {

        if (state == InputState.ERROR) {
            return false;
        }

        if (ch < '0' || ch > '9') {
            return false;
        }

        String input = currentInput.toString();

        // 計算結果が表示されている場合は新しい計算を開始
        if (state == InputState.READY
                && leftOperand != null
                && pendingOp == null) {

            leftOperand = null;
            currentInput.setLength(0);
            input = "";
        }

        // マイナスだけが入力されている場合
        if (input.equals("-")) {
            currentInput.append(ch);
            state = InputState.INPUT_NUMBER;
            return true;
        }

        // 0の後に0を入力しても増やさない
        if (input.equals("0")) {
            if (ch == '0') {
                return false;
            }

            currentInput.setCharAt(0, ch);
            state = InputState.INPUT_NUMBER;
            return true;
        }

        // -0の後は数字を追加しない
        if (input.equals("-0")) {
            return false;
        }

        // 最大入力桁数の確認
        if (countDigits(input) >= maxDigits) {
            return false;
        }

        currentInput.append(ch);
        state = InputState.INPUT_NUMBER;

        return true;
    }

    /**
     * 小数点を入力する
     *
     * @return 入力できた場合はtrue
     */
    public boolean appendDot() {

        if (state == InputState.ERROR) {
            return false;
        }

        // 計算結果が表示されている場合は入力しない
        if (state == InputState.READY
                && leftOperand != null
                && pendingOp == null) {
            return false;
        }

        String input = currentInput.toString();

        // すでに小数点がある場合
        if (input.contains(".")) {
            return false;
        }

        if (currentInput.length() == 0) {
            currentInput.append("0.");
        } else if (input.equals("-")) {
            currentInput.append("0.");
        } else {
            currentInput.append(".");
        }

        state = InputState.INPUT_NUMBER;
        return true;
    }

    /**
     * 演算子を入力する
     *
     * @param op 入力する演算子
     */
    public void inputOperator(Operator op) {

        if (state == InputState.ERROR) {
            return;
        }

        String input = currentInput.toString();

        // 小数点で終わっている場合は演算子を入力しない
        if (input.endsWith(".")) {
            return;
        }

        // 計算結果が表示されている場合
        if (state == InputState.READY
                && leftOperand != null
                && pendingOp == null) {

            // 計算結果が0でマイナスを押した場合は負数入力
            if (leftOperand.compareTo(BigDecimal.ZERO) == 0
                    && op == Operator.SUB) {

                leftOperand = null;
                currentInput.setLength(0);
                currentInput.append("-");
                state = InputState.INPUT_NUMBER;
                return;
            }

            pendingOp = op;
            state = InputState.INPUT_OPERATOR;
            return;
        }

        // 最初にマイナスを押した場合
        if (currentInput.length() == 0
                && leftOperand == null
                && op == Operator.SUB) {

            currentInput.append("-");
            state = InputState.INPUT_NUMBER;
            return;
        }

        // -0の場合は演算子を入力しない
        if (input.equals("-0") || input.equals("-")) {
            return;
        }

        // 演算子の直後に別の演算子を押した場合
        // 直前の演算子を変更する
        if (currentInput.length() == 0
                && state == InputState.INPUT_OPERATOR) {

            pendingOp = op;
            return;
        }

        // 数字が入力されていない場合
        if (currentInput.length() == 0) {
            return;
        }

        // 0の後のマイナスは負数入力として扱う
        if (input.equals("0") && op == Operator.SUB) {
            currentInput.setLength(0);
            currentInput.append("-");
            state = InputState.INPUT_NUMBER;
            return;
        }

        BigDecimal currentValue =
                new BigDecimal(currentInput.toString());

        if (leftOperand == null) {
            leftOperand = currentValue;

        } else if (pendingOp != null) {
            leftOperand = calculate(
                    leftOperand, currentValue, pendingOp);
        }

        pendingOp = op;
        currentInput.setLength(0);
        state = InputState.INPUT_OPERATOR;
    }

    /**
     * 計算を実行する
     */
    public void equalsOp() {

        if (state == InputState.ERROR) {
            return;
        }

        if (pendingOp == null || currentInput.length() == 0) {
            return;
        }

        String input = currentInput.toString();

        if (input.equals("-") || input.endsWith(".")) {
            return;
        }

        BigDecimal rightOperand = new BigDecimal(input);

        leftOperand = calculate(
                leftOperand, rightOperand, pendingOp);

        pendingOp = null;
        currentInput.setLength(0);
        state = InputState.READY;
    }

    /**
     * 四則演算を実行する
     *
     * @param left 左辺
     * @param right 右辺
     * @param op 演算子
     * @return 計算結果
     */
    private BigDecimal calculate(
            BigDecimal left,
            BigDecimal right,
            Operator op) {

        switch (op) {

            case ADD:
                return left.add(right);

            case SUB:
                return left.subtract(right);

            case MUL:
                return left.multiply(right);

            case DIV:

                if (right.compareTo(BigDecimal.ZERO) == 0) {

                    currentInput.setLength(0);
                    currentInput.append("エラー");
                    state = InputState.ERROR;

                    throw new ArithmeticException("エラー");
                }

                return left.divide(
                        right, 8, RoundingMode.HALF_UP);

            default:
                throw new IllegalArgumentException(
                        "不正な演算子です。");
        }
    }

    /**
     * 数値に含まれる数字の桁数を数える
     *
     * @param input 入力文字列
     * @return 数字の桁数
     */
    private int countDigits(String input) {

        return input.replace("-", "")
                    .replace(".", "")
                    .length();
    }

    /**
     * 電卓の状態を初期化する
     */
    public void clearAll() {

        leftOperand = null;
        currentInput.setLength(0);
        pendingOp = null;
        state = InputState.READY;
    }

    /**
     * 画面に表示する文字列を取得する
     *
     * @return 表示文字列
     */
    public String getDisplayText() {

        if (state == InputState.ERROR) {
            return currentInput.toString();
        }

        String operatorText = "";

        if (pendingOp != null) {

            switch (pendingOp) {

                case ADD:
                    operatorText = " +";
                    break;

                case SUB:
                    operatorText = " -";
                    break;

                case MUL:
                    operatorText = " ×";
                    break;

                case DIV:
                    operatorText = " ÷";
                    break;
            }
        }

        if (currentInput.length() > 0) {

            if (leftOperand != null && pendingOp != null) {
                return FormatterUtil.formatForDisplay(
                        leftOperand, maxDigits)
                        + operatorText + " "
                        + currentInput.toString();
            }

            return currentInput.toString();
        }

        if (leftOperand != null) {
            return FormatterUtil.formatForDisplay(
                    leftOperand, maxDigits) + operatorText;
        }

        return "0";
    }
}
