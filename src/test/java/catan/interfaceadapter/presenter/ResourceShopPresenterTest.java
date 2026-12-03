package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import catan.usecase.resourceshop.ResourceShopOutputData;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ResourceShopPresenterTest {

  private final ResourceShopViewModel viewModel = new ResourceShopViewModel(4, 1);
  private final AtomicInteger refreshCount = new AtomicInteger();

  private final ResourceShopPresenter presenter =
      new ResourceShopPresenter(viewModel, refreshCount::incrementAndGet);

  @Test
  void presentsSuccessfulExchange() {
    presenter.prepareSuccessView(new ResourceShopOutputData("Ann", "BRICK", "LUMBER", 4, 1));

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

    presenter.prepareSuccessView(new ResourceShopOutputData("Ann", "GRAIN", "ORE", 4, 1));

    assertEquals("Successfully exchanged 4 Grain for 1 Ore.", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void clearsPreviousSuccessAfterFailedExchange() {
    presenter.prepareSuccessView(new ResourceShopOutputData("Ann", "WOOL", "BRICK", 4, 1));

    presenter.prepareFailView("Insufficient resources.");

    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("Insufficient resources.", viewModel.getErrorMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void refreshesGameStatusAfterEverySuccessfulExchange() {
    presenter.prepareSuccessView(new ResourceShopOutputData("Ann", "BRICK", "LUMBER", 4, 1));

    presenter.prepareSuccessView(new ResourceShopOutputData("Ann", "GRAIN", "ORE", 4, 1));

    assertEquals(2, refreshCount.get());
    assertEquals("Successfully exchanged 4 Grain for 1 Ore.", viewModel.getSuccessMessage());
  }

  @Test
  void usesExchangeAmountsFromOutputData() {
    presenter.prepareSuccessView(new ResourceShopOutputData("Ann", "ORE", "WOOL", 8, 2));

    assertEquals("Successfully exchanged 8 Ore for 2 Wool.", viewModel.getSuccessMessage());
    assertEquals(1, refreshCount.get());
  }

  @Test
  void theTradeBecomesThePreviousActionWithTheAmountsTraded() {
    GameViewModel game = new GameViewModel();
    ResourceShopPresenter withGame =
        new ResourceShopPresenter(viewModel, refreshCount::incrementAndGet, game);

    withGame.prepareSuccessView(new ResourceShopOutputData("Ann", "ORE", "WOOL", 4, 1));

    assertEquals(
        List.of(
            ActionPart.words("Ann traded "),
            ActionPart.resource("4 Ore", "ORE"),
            ActionPart.words(" for "),
            ActionPart.resource("1 Wool", "WOOL"),
            ActionPart.words(".")),
        game.getPreviousAction());
  }

  @Test
  void aFailedTradeLeavesThePreviousActionAlone() {
    GameViewModel game = new GameViewModel();
    ResourceShopPresenter withGame =
        new ResourceShopPresenter(viewModel, refreshCount::incrementAndGet, game);

    withGame.prepareFailView("You do not have enough resources.");

    assertEquals(List.of(), game.getPreviousAction());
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
