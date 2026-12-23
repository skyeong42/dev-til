/**
 * Java try / catch 예외 처리 기본 예제
 *
 * 회사 코드와 무관한 학습용 예제입니다.
 * 숫자 변환·나눗셈 같은 흔한 상황으로 예외 처리를 연습합니다.
 */
public class TryCatchBasics {

    public static void main(String[] args) {
        System.out.println("1) 기본 try / catch");
        System.out.println("  100 / \"5\"  = " + safeDivide(100, "5"));
        System.out.println("  100 / \"abc\" = " + safeDivide(100, "abc")); // 변환 실패
        System.out.println("  100 / \"0\"  = " + safeDivide(100, "0"));   // 0으로 나누기

        System.out.println();
        System.out.println("2) 사용자 정의 예외");
        try {
            checkAge(20);   // 통과
            System.out.println("  20세 → 통과");
            checkAge(-3);   // 예외 발생
        } catch (InvalidAgeException e) {
            System.out.println("  처리된 오류: " + e.getMessage());
        }
    }

    /**
     * 문자로 들어온 나누는 수를 숫자로 바꿔 나눈다.
     * 변환 실패·0으로 나누기를 각각 구분해 처리한다.
     *
     * @return 계산 결과, 실패하면 설명 문자열
     */
    static String safeDivide(int numerator, String divisorText) {
        try {
            int divisor = Integer.parseInt(divisorText); // 숫자 아니면 NumberFormatException
            int result = numerator / divisor;            // 0이면 ArithmeticException
            return String.valueOf(result);

        } catch (NumberFormatException e) {
            // 좁은 예외를 먼저 잡는다
            return "[오류] 숫자가 아닙니다: \"" + divisorText + "\"";

        } catch (ArithmeticException e) {
            return "[오류] 0으로 나눌 수 없습니다";

        } finally {
            // 성공·실패와 상관없이 항상 실행된다 (정리용)
            // 실제로는 파일·DB 연결 닫기 등에 쓴다
        }
    }

    /** 나이가 음수면 직접 만든 예외를 던진다. */
    static void checkAge(int age) throws InvalidAgeException {
        if (age < 0) {
            throw new InvalidAgeException("나이는 0 이상이어야 합니다 (입력값: " + age + ")");
        }
    }
}

/** 상황에 맞게 직접 만든 예외. */
class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}
