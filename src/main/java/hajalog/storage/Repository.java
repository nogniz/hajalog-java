package hajalog.storage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * 저장소 공통 규격.
 * T는 저장할 객체, ID는 그 객체를 구분하는 키의 타입.
 */
public interface Repository<T, ID> {

    void save(T item) throws IOException;

    Optional<T> findById(ID id);

    List<T> findAll();

    void delete(ID id) throws IOException;
}
