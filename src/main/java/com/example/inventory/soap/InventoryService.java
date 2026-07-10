package com.example.inventory.soap;

// PAIN POINT (JDK API removed at Java 11, library-supplied namespace):
// JAX-WS was stripped out of the JDK itself starting at Java 11. These types
// come transitively from the cxf-spring-boot-starter-jaxws dependency in
// pom.xml. On CXF 3.x they are javax.jws.*; CXF 4.x supplies the same
// annotations under jakarta.jws.* instead -- so this import changes as a
// DIRECT CONSEQUENCE of the pom.xml dependency upgrade, not a standalone edit.
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService
public interface InventoryService {

    @WebMethod
    int checkStock(@WebParam(name = "productCode") String productCode);

    @WebMethod
    boolean reserveStock(@WebParam(name = "productCode") String productCode,
                          @WebParam(name = "quantity") int quantity);
}
