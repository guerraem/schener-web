/**
 * The rules engine of <em>Schenèr – la via contesa</em>.
 *
 * <p>Everything below this package is plain Java: no Spring, no JSON, no HTTP. The entry point is
 * {@link it.schener.engine.game.Game}.</p>
 *
 * <ul>
 *   <li>{@code card} – the 72 cards and the piles they are drawn from</li>
 *   <li>{@code board} – the grid, the cities, the cargo rows and the changes to the road</li>
 *   <li>{@code movement} – which cards a character can reach</li>
 *   <li>{@code special} – the effects of the nine special cards</li>
 *   <li>{@code game} – players, turns, decisions and the flow of a match</li>
 * </ul>
 */
package it.schener.engine;
