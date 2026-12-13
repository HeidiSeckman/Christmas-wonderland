using System;
using System.Collections.Generic;
using Microsoft.Xna.Framework;
using Microsoft.Xna.Framework.Graphics;
using StardewModdingAPI;
using StardewModdingAPI.Events;
using StardewValley;
using StardewValley.Objects;

namespace ChristmasWonderlandSDV
{
    public class ModEntry : Mod
    {
        private Texture2D Pixel = null!;
        private int TickCounter = 0;
        private float SleighX = -200f;
        private readonly HashSet<string> DecoratedLocations = new();

        public override void Entry(IModHelper helper)
        {
            Pixel = new Texture2D(Game1.graphics.GraphicsDevice, 1, 1);
            Pixel.SetData(new[] { Color.White });

            helper.Events.GameLoop.DayStarted += OnDayStarted;
            helper.Events.GameLoop.UpdateTicked += OnUpdateTicked;
            helper.Events.Player.Warped += OnWarped;
            helper.Events.Display.RenderedWorld += OnRenderedWorld;
        }

        private void OnDayStarted(object? sender, DayStartedEventArgs e)
        {
            DecoratedLocations.Clear();
            ForceWinterWonderland(Game1.currentLocation);
        }

        private void OnWarped(object? sender, WarpedEventArgs e)
        {
            if (e.IsLocalPlayer)
            {
                ForceWinterWonderland(e.NewLocation);
            }
        }

        private void ForceWinterWonderland(GameLocation location)
        {
            if (location == null) return;

            Game1.isSnowing = true;
            Game1.isRaining = false;
            Game1.isLightning = false;
            Game1.weatherIcon = 7;

            if (Game1.timeOfDay < 1900)
            {
                Game1.timeOfDay = 1930;
            }

            if (Game1.currentSong?.Name != "winter1")
            {
                Game1.changeMusicTrack("winter1");
            }

            if (location.IsOutdoors && DecoratedLocations.Add(location.NameOrUniqueName))
            {
                PlaceNorthPoleDecorations(location);
            }
        }

        private void PlaceNorthPoleDecorations(GameLocation location)
        {
            Vector2 playerTile = Game1.player.Tile;
            Vector2[] treeOffsets = { new(-4, -3), new(5, -3), new(-4, 4), new(5, 4) };

            foreach (Vector2 offset in treeOffsets)
            {
                Vector2 tile = playerTile + offset;
                if (location.CanItemBePlacedHere(tile))
                {
                    var tree = new Furniture("1440", tile);
                    location.furniture.Add(tree);
                }
            }
        }

        private void OnUpdateTicked(object? sender, UpdateTickedEventArgs e)
        {
            if (!Context.IsWorldReady) return;
            TickCounter++;

            Game1.isSnowing = true;
            Game1.isRaining = false;

            if (Game1.timeOfDay < 1900)
            {
                Game1.timeOfDay = 1930;
            }

            SleighX += 3.5f;
            float maxWidth = (Game1.currentLocation?.Map?.DisplayWidth ?? 3000) + 400f;
            if (SleighX > maxWidth)
            {
                SleighX = -300f;
            }

            if (TickCounter % 360 == 0 && Game1.currentLocation != null && Game1.currentLocation.IsOutdoors)
            {
                DropSantaPresent(Game1.currentLocation);
                Game1.playSound("santa");
                Game1.addHUDMessage(new HUDMessage("Ho! Ho! Ho! Santa dropped a Christmas Present nearby!", 2));
            }
        }

        private void DropSantaPresent(GameLocation location)
        {
            Vector2 dropTile = Game1.player.Tile + new Vector2(Game1.random.Next(-5, 6), Game1.random.Next(-4, 5));
            if (!location.CanItemBePlacedHere(dropTile)) return;

            var chest = new Chest(true, dropTile)
            {
                playerChoiceColor = { Value = Color.Crimson }
            };
            chest.Items.Add(ItemRegistry.Create("(O)223", 5));
            chest.Items.Add(ItemRegistry.Create("(O)72", 2));
            chest.Items.Add(ItemRegistry.Create("(O)337", 3));
            chest.Items.Add(ItemRegistry.Create("(O)74", 1));
            location.objects[dropTile] = chest;
        }

        private void OnRenderedWorld(object? sender, RenderedWorldEventArgs e)
        {
            if (!Context.IsWorldReady || Game1.currentLocation == null) return;
            SpriteBatch b = e.SpriteBatch;

            foreach (NPC npc in Game1.currentLocation.characters)
            {
                Vector2 screenPos = Game1.GlobalToLocal(Game1.viewport, npc.Position);
                Color sweaterColor = (npc.Name.GetHashCode() % 2 == 0) ? Color.Crimson : Color.ForestGreen;

                b.Draw(Pixel, new Rectangle((int)screenPos.X + 14, (int)screenPos.Y + 42, 36, 26), sweaterColor * 0.92f);
                b.Draw(Pixel, new Rectangle((int)screenPos.X + 14, (int)screenPos.Y + 52, 36, 4), Color.Gold);
                b.Draw(Pixel, new Rectangle((int)screenPos.X + 18, (int)screenPos.Y - 6, 28, 12), Color.Red);
                b.Draw(Pixel, new Rectangle((int)screenPos.X + 16, (int)screenPos.Y + 4, 32, 5), Color.White);
            }

            if (!Game1.currentLocation.IsOutdoors) return;

            Color[] bulbColors = { Color.Red, Color.LimeGreen, Color.Gold, Color.DeepSkyBlue, Color.Magenta };
            for (int row = 0; row < 2; row++)
            {
                int baseY = 80 + row * 120;
                for (int x = 0; x < Game1.viewport.Width; x += 48)
                {
                    int sag = (int)(Math.Sin((x % 192) / 192.0 * Math.PI) * 22);
                    Color c = bulbColors[Math.Abs((x / 48) + row + (TickCounter / 15)) % bulbColors.Length];
                    b.Draw(Pixel, new Rectangle(x, baseY + sag, 10, 14), c);
                    b.Draw(Pixel, new Rectangle(x - 3, baseY + sag - 3, 16, 20), c * 0.35f);
                }
            }

            float sleighScreenX = SleighX - Game1.viewport.X;
            float sleighScreenY = 140f + (float)Math.Sin(TickCounter * 0.05) * 18f;

            b.Draw(Pixel, new Rectangle((int)sleighScreenX, (int)sleighScreenY, 84, 32), Color.DarkRed);
            b.Draw(Pixel, new Rectangle((int)sleighScreenX - 6, (int)sleighScreenY + 32, 98, 6), Color.Gold);
            b.Draw(Pixel, new Rectangle((int)sleighScreenX + 22, (int)sleighScreenY - 22, 26, 22), Color.Red);
            b.Draw(Pixel, new Rectangle((int)sleighScreenX + 26, (int)sleighScreenY - 32, 18, 10), Color.Crimson);

            for (int r = 1; r <= 4; r++)
            {
                int rx = (int)sleighScreenX + 95 + (r * 38);
                int ry = (int)sleighScreenY + 6 + (int)(Math.Sin(TickCounter * 0.12 + r) * 5);
                b.Draw(Pixel, new Rectangle(rx, ry, 26, 16), Color.SaddleBrown);
                b.Draw(Pixel, new Rectangle(rx + 18, ry - 10, 10, 12), Color.SaddleBrown);
                b.Draw(Pixel, new Rectangle((int)sleighScreenX + 84, (int)sleighScreenY + 14, rx - (int)sleighScreenX - 84, 2), Color.Gold);

                if (r == 4)
                {
                    b.Draw(Pixel, new Rectangle(rx + 28, ry - 6, 8, 8), Color.Red);
                    b.Draw(Pixel, new Rectangle(rx + 25, ry - 9, 14, 14), Color.Red * 0.45f);
                }
            }
        }
    }
}
