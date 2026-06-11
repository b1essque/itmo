public class SumFloat {
    public static void main(String[] args) {

        float sum = 0;

        StringBuilder number = new StringBuilder();

        for (int i = 0; i < args.length; i++) {
            number = new StringBuilder();
            for (int j = 0; j < args[i].length(); j++) {
                if (!Character.isWhitespace(args[i].charAt(j))) {
                    number.append(args[i].charAt(j));
                } else if (number.length() > 0) {
                    sum += Float.valueOf(number.toString());
                    number = new StringBuilder();
                }
            }
            if (number.length() > 0) {
                sum += Float.valueOf(number.toString());
            }
        }
        System.out.println(sum);
    }
}
