package juloo.keyboard2;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** Quick settings tile that shows the keyboard on demand, including over apps
    that do not have a text field focused (eg. RDP, VNC clients, games).
    The tile must be added to the quick settings panel by the user. */
public class ShowKeyboardTile extends TileService
{
  @Override
  public void onClick()
  {
    super.onClick();
    if (Keyboard2.is_showing())
    {
      Keyboard2.hide_from_anywhere();
    }
    else if (!Keyboard2.show_from_anywhere())
    {
      toast(R.string.tile_keyboard_not_running);
    }
    update_tile();
  }

  @Override
  public void onStartListening()
  {
    super.onStartListening();
    update_tile();
  }

  private void update_tile()
  {
    Tile tile = getQsTile();
    if (tile == null)
      return;
    boolean showing = Keyboard2.is_showing();
    tile.setLabel(getString(showing ?
          R.string.tile_hide_keyboard : R.string.tile_show_keyboard));
    tile.setState(showing ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
    tile.updateTile();
  }

  private void toast(int res)
  {
    Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
  }
}
