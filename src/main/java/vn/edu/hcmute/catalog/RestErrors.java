package vn.edu.hcmute.catalog;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingRequestValueException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
class RestErrors {
    record ErrorResponse(String message) {}

    @ExceptionHandler(CatalogException.class)
    ResponseEntity<ErrorResponse> catalogError(CatalogException ex) {
        return ResponseEntity.status(ex.status()).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> integrityError() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Tên đã tồn tại hoặc dữ liệu đang được bản ghi khác sử dụng."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErrorResponse> concurrentChange() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Dữ liệu vừa thay đổi. Hãy tải lại danh sách."));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingRequestValueException.class})
    ResponseEntity<ErrorResponse> malformedInput() {
        return ResponseEntity.badRequest().body(new ErrorResponse("Dữ liệu gửi lên thiếu hoặc sai định dạng."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErrorResponse> oversizedImage() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(new ErrorResponse("Ảnh tối đa 2 MB."));
    }
}
