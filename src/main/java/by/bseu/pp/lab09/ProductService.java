package by.bseu.pp.lab09;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;
@Service
@Transactional
public class ProductService {
 private final ProductRepository repository;
 public ProductService(ProductRepository repository){this.repository=repository;}
 @Transactional(readOnly=true)
 public List<ProductResponse> list(){return repository.findAll().stream().map(ProductResponse::from).toList();}
 @Transactional(readOnly=true)
 public ProductResponse get(long id){return ProductResponse.from(repository.findById(id).orElseThrow(()->new NotFoundException(id)));}
 public ProductResponse create(ProductRequest request) {
  try {
   Product saved = repository.insert(request);
   return ProductResponse.from(saved);
  } catch (DuplicateKeyException e) {
   throw new ConflictException("SKU уже используется: " + request.sku());
  }
 }
 public ProductResponse update(long id, ProductRequest request) {
  try {
   boolean updated = repository.update(id, request);
   if (!updated) {
    throw new NotFoundException(id);
   }
   return get(id);
  } catch (DuplicateKeyException e) {
   throw new ConflictException("SKU уже используется: " + request.sku());
  }
 }
 public ProductResponse changeStock(long id, StockRequest request) {
  get(id); // 404, если товара нет

  if (request.delta() == 0) {
   throw new ConflictException("Delta не может быть равен нулю");
  }

  boolean changed = repository.changeStock(id, request.delta());
  if (!changed) {
   throw new ConflictException("Недопустимый итоговый остаток");
  }

  return get(id);
 }
 public void delete(long id){if(!repository.delete(id))throw new NotFoundException(id);}
}
