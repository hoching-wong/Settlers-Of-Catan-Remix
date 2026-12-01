package catan.interfaceadapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.usecase.resourceshop.ResourceShopInputBoundary;
import catan.usecase.resourceshop.ResourceShopInputData;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResourceShopControllerTest {

  private final List<ResourceShopInputData> receivedInputs = new ArrayList<>();

  private final ResourceShopInputBoundary interactor = receivedInputs::add;

  private final ResourceShopController controller = new ResourceShopController(interactor);

  @Test
  void passesSelectedResourcesToInteractor() {
    controller.execute("BRICK", "LUMBER");

    assertEquals(List.of(new ResourceShopInputData("BRICK", "LUMBER")), receivedInputs);
  }

  @Test
  void passesMultipleExchangeRequestsToInteractor() {
    controller.execute("BRICK", "LUMBER");
    controller.execute("GRAIN", "ORE");

    assertEquals(
        List.of(
            new ResourceShopInputData("BRICK", "LUMBER"),
            new ResourceShopInputData("GRAIN", "ORE")),
        receivedInputs);
  }

  @Test
  void passesMissingOfferedResourceToInteractor() {
    controller.execute(null, "LUMBER");

    assertEquals(List.of(new ResourceShopInputData(null, "LUMBER")), receivedInputs);
  }

  @Test
  void passesMissingRequestedResourceToInteractor() {
    controller.execute("BRICK", null);

    assertEquals(List.of(new ResourceShopInputData("BRICK", null)), receivedInputs);
  }

  @Test
  void passesIdenticalResourcesToInteractor() {
    controller.execute("BRICK", "BRICK");

    assertEquals(List.of(new ResourceShopInputData("BRICK", "BRICK")), receivedInputs);
  }

  @Test
  void rejectsNullInteractor() {
    assertThrows(NullPointerException.class, () -> new ResourceShopController(null));
  }
}
