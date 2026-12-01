package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import catan.usecase.resourceshop.ResourceShopOutputData;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ResourceShopPresenterTest {

  private final ResourceShopViewModel viewModel = new ResourceShopViewModel(4, 1);
  private final AtomicInteger refreshCount = new AtomicInteger();

  private final ResourceShopPresenter presenter =
      new ResourceShopPresenter(viewModel, refreshCount::incrementAndGet);

  @Test
  void presentsSuccessfulExchange() {
    presenter.prepareSuccessView(new ResourceShopOutputData("BRICK", "LUMBER", 4, 1));

    assertEquals("Successfully exchanged 4 Brick for 1 Lumber.", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void presentsFailedExchange() {
    presenter.prepareFailView("You do not have enough resources.");

    assertEquals("You do not have enough resources.", viewModel.getErrorMessage());
    assertEquals("", viewModel.getSuccessMessage());
    assertEquals(0, refreshCount.get());
  }

  @Test
  void clearsPreviousErrorAfterSuccessfulExchange() {
    presenter.prepareFailView("Insufficient resources.");

    presenter.prepareSuccessView(new ResourceShopOutputData("GRAIN", "ORE", 4, 1));

    assertEquals("Successfully exchanged 4 Grain for 1 Ore.", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void clearsPreviousSuccessAfterFailedExchange() {
    presenter.prepareSuccessView(new ResourceShopOutputData("WOOL", "BRICK", 4, 1));

    presenter.prepareFailView("Insufficient resources.");

    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("Insufficient resources.", viewModel.getErrorMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void refreshesGameStatusAfterEverySuccessfulExchange() {
    presenter.prepareSuccessView(new ResourceShopOutputData("BRICK", "LUMBER", 4, 1));

    presenter.prepareSuccessView(new ResourceShopOutputData("GRAIN", "ORE", 4, 1));

    assertEquals(2, refreshCount.get());
    assertEquals("Successfully exchanged 4 Grain for 1 Ore.", viewModel.getSuccessMessage());
  }

  @Test
  void usesExchangeAmountsFromOutputData() {
    presenter.prepareSuccessView(new ResourceShopOutputData("ORE", "WOOL", 8, 2));

    assertEquals("Successfully exchanged 8 Ore for 2 Wool.", viewModel.getSuccessMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void rejectsNullViewModel() {
    assertThrows(
        NullPointerException.class,
        () -> new ResourceShopPresenter(null, refreshCount::incrementAndGet));
  }

  @Test
  void rejectsNullRefreshCallback() {
    assertThrows(NullPointerException.class, () -> new ResourceShopPresenter(viewModel, null));
  }
}
