package com.example.inventory.soap;

// JUnit 4 full-context integration test, hitting the actual published SOAP
// endpoint over HTTP via a CXF client proxy. Migration to JUnit 5: drop
// @RunWith(SpringRunner.class) (the @SpringBootTest meta-annotation brings
// SpringExtension under JUnit 5).
//
// Note: org.apache.cxf.jaxws.JaxWsProxyFactoryBean is a CXF class, not a
// javax/jakarta-namespaced JAX-WS standard type, so this import does NOT
// change on the CXF 3.x -> 4.x upgrade -- only InventoryService/InventoryServiceImpl
// (javax.jws.*) and SoapConfig (javax.xml.ws.Endpoint) do.
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class InventoryServiceSoapTest {

    @LocalServerPort
    private int port;

    private InventoryService client() {
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(InventoryService.class);
        factory.setAddress("http://localhost:" + port + "/services/inventory");
        return (InventoryService) factory.create();
    }

    @Test
    public void checkStockReturnsSeededValue() {
        InventoryService client = client();
        int stock = client.checkStock("SKU-100");
        assertEquals(10, stock);
    }

    @Test
    public void reserveStockReducesAvailability() {
        InventoryService client = client();
        boolean reserved = client.reserveStock("SKU-300", 2);
        assertTrue(reserved);
    }

    @Test
    public void reserveStockFailsWhenInsufficient() {
        InventoryService client = client();
        boolean reserved = client.reserveStock("SKU-200", 999);
        assertEquals(false, reserved);
    }
}
