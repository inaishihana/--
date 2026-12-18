
package 電卓;

/**
 * ModelとViewをつなぐコントローラー
 */
public class CalculatorController {

    /** 計算処理を担当するModel */
    private final CalculatorModel model;

    /** 画面表示を担当するView */
    private final CalculatorFrame view;

    /**
     * コンストラクタ
     *
     * @param model 計算処理
     * @param view 画面表示
     */
    public CalculatorController(
            CalculatorModel model,
            CalculatorFrame view) {

        this.model = model;
        this.view = view;
    }

    /**
     * 数字ボタンを押したときの処理
     *
     * @param ch 入力する数字
     */
    public void onDigit(char ch) {
        model.appendDigit(ch);
        refresh();
    }

    /**
     * 小数点ボタンを押したときの処理
     */
    public void onDot() {
        model.appendDot();
        refresh();
    }

    /**
     * 演算子ボタンを押したときの処理
     *
     * @param op 演算子
     */
    public void onOperator(Operator op) {

        try {
            model.inputOperator(op);
            refresh();

        } catch (ArithmeticException e) {
            showError();
        }
    }

    /**
     * イコールボタンを押したときの処理
     */
    public void onEquals() {

        try {
            model.equalsOp();
            refresh();

        } catch (ArithmeticException e) {
            showError();
        }
    }

    /**
     * クリアボタンを押したときの処理
     */
    public void onClear() {
        model.clearAll();
        refresh();
    }

    /**
     * 画面表示を更新する
     */
    private void refresh() {
        view.setDisplay(model.getDisplayText());
    }

    /**
     * エラーメッセージを画面に表示する
     */
    private void showError() {
        refresh();
    }
}
