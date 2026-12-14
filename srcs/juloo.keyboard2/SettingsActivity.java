package juloo.keyboard2;

import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.widget.Toast;

public class SettingsActivity extends PreferenceActivity
{
  @Override
  public void onCreate(Bundle savedInstanceState)
  {
    super.onCreate(savedInstanceState);
    // The preferences can't be read when in direct-boot mode. Avoid crashing
    // and don't allow changing the settings.
    // Run the config migration on this prefs as it might be different from the
    // one used by the keyboard, which have been migrated.
    try
    {
      Config.migrate(getPreferenceManager().getSharedPreferences());
    }
    catch (Exception _e) { fallbackEncrypted(); return; }
    addPreferencesFromResource(R.xml.settings);

    boolean foldableDevice = FoldStateTracker.isFoldableDevice(this);
    findPreference("margin_bottom_portrait_unfolded").setEnabled(foldableDevice);
    findPreference("margin_bottom_landscape_unfolded").setEnabled(foldableDevice);
    findPreference("horizontal_margin_portrait_unfolded").setEnabled(foldableDevice);
    findPreference("horizontal_margin_landscape_unfolded").setEnabled(foldableDevice);
    findPreference("keyboard_height_unfolded").setEnabled(foldableDevice);
    findPreference("keyboard_height_landscape_unfolded").setEnabled(foldableDevice);
    findPreference("show_keyboard_tile")
      .setOnPreferenceClickListener(this::add_show_keyboard_tile);
  }

  /** Add the "Show keyboard" quick settings tile. Android 13 and up can ask the
      system to add it, older versions have to do it by hand. */
  private boolean add_show_keyboard_tile(Preference _pref)
  {
    if (Build.VERSION.SDK_INT < 33)
    {
      toast(R.string.pref_show_keyboard_tile_manual);
      return true;
    }
    StatusBarManager sbm = getSystemService(StatusBarManager.class);
    sbm.requestAddTileService(
        new ComponentName(this, ShowKeyboardTile.class),
        getString(R.string.tile_show_keyboard),
        Icon.createWithResource(this, R.drawable.ic_show_keyboard),
        getMainExecutor(),
        result -> toast(result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED
          || result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
          ? R.string.pref_show_keyboard_tile_added
          : R.string.pref_show_keyboard_tile_manual));
    return true;
  }

  private void toast(int res)
  {
    Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
  }

  void fallbackEncrypted()
  {
    // Can't communicate with the user here.
    finish();
  }

  protected void onStop()
  {
    DirectBootAwarePreferences
      .copy_preferences_to_protected_storage(this,
          getPreferenceManager().getSharedPreferences());
    super.onStop();
  }
}
