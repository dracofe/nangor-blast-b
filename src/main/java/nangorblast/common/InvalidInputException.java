package nangorblast.common;

/** Input pemain tidak sesuai pilihan yang tersedia (mis. pilihan menu di luar jangkauan). F09.1.2.6 */
public class InvalidInputException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
