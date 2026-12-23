package com.cracker.profiles;

import com.cracker.settings.ReversalSettings;
import com.cracker.settings.Settings;

public record Profile(
	
    String name,
    
    Settings settings,
    
    ReversalSettings reversalSettings

) {

}
