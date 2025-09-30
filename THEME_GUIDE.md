# WellNest App - Theme Guide

## 🎨 **Current Theme: "Calm & Natural"**

Your WellNest app now has a beautifully designed theme system optimized for wellness and mental health apps.

## 🌟 **Main Theme Features:**

### **Light Theme (Default)**
- **Primary**: Teal (#4DB6AC) - Calm, peaceful, associated with wellness
- **Secondary**: Soft Blue (#64B5F6) - Hydration, water, tranquility  
- **Tertiary**: Coral (#FF8A65) - Warmth, positivity, energy
- **Background**: Clean off-white (#F9FAFB) - Minimal, easy on eyes
- **Text**: Dark gray (#212121) - High readability

### **Dark Theme (Night Mode)**
- **Primary**: Teal (#4DB6AC) - Consistent brand color
- **Background**: Dark gray (#121212) - Reduces eye strain
- **Text**: White (#FFFFFF) - High contrast for readability
- **Surfaces**: Dark surfaces with proper elevation

## 🎯 **Why This Theme is Perfect for WellNest:**

### **1. Psychological Benefits:**
- **Teal**: Promotes calmness, reduces anxiety, associated with healing
- **Soft Blue**: Creates sense of peace, linked to water and hydration
- **Coral**: Adds warmth and positivity without being overwhelming
- **Clean Backgrounds**: Reduces visual clutter, promotes focus

### **2. Wellness App Best Practices:**
- **Non-aggressive colors**: Won't trigger stress or anxiety
- **High contrast**: Easy to read for all users
- **Consistent branding**: Builds trust and recognition
- **Accessibility**: Works well for users with visual impairments

## 🎨 **Available Theme Variants:**

### **Mood-Based Themes:**
- `Theme.WellNest.Happy` - Bright yellow for positive moods
- `Theme.WellNest.Sad` - Soft blue for supportive mood tracking
- `Theme.WellNest.Neutral` - Gray for balanced states

### **Activity-Based Themes:**
- `Theme.WellNest.Calm` - Light teal for meditation
- `Theme.WellNest.Energized` - Coral for exercise
- `Theme.WellNest.Hydration` - Blue for water tracking
- `Theme.WellNest.Night` - Dark theme for evening use

### **Seasonal Themes:**
- `Theme.WellNest.Spring` - Green for renewal
- `Theme.WellNest.Summer` - Orange for energy
- `Theme.WellNest.Autumn` - Warm orange for comfort
- `Theme.WellNest.Winter` - Cool blue for reflection

### **Accessibility Themes:**
- `Theme.WellNest.HighContrast` - Black/white for maximum contrast
- `Theme.WellNest.ReducedMotion` - Minimal animations for sensitivity

## 🚀 **How to Use Different Themes:**

### **1. Change Theme in Code:**
```kotlin
// In your Activity's onCreate()
setTheme(R.style.Theme_WellNest_Calm)  // For meditation
setTheme(R.style.Theme_WellNest_Energized)  // For exercise
setTheme(R.style.Theme_WellNest_Hydration)  // For water tracking
```

### **2. Dynamic Theme Switching:**
```kotlin
// Switch theme based on time of day
val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
when {
    hour in 6..17 -> setTheme(R.style.Theme_WellNest)
    hour in 18..22 -> setTheme(R.style.Theme_WellNest_Night)
    else -> setTheme(R.style.Theme_WellNest_Night)
}
```

### **3. User Preference Themes:**
```kotlin
// Let users choose their preferred theme
val themePreference = sharedPreferences.getString("theme", "default")
when (themePreference) {
    "calm" -> setTheme(R.style.Theme_WellNest_Calm)
    "energized" -> setTheme(R.style.Theme_WellNest_Energized)
    "night" -> setTheme(R.style.Theme_WellNest_Night)
    else -> setTheme(R.style.Theme_WellNest)
}
```

## 🎨 **Typography System:**

### **Font Hierarchy:**
- **Display**: 36sp - For app titles and major headings
- **Headline**: 24-32sp - For section headers
- **Title**: 14-22sp - For card titles and important text
- **Body**: 12-16sp - For regular content
- **Label**: 11-14sp - For small labels and captions

### **Special Styles:**
- **Motivational**: Teal, italic - For encouraging messages
- **Progress**: Blue - For progress indicators
- **Achievement**: Gold - For achievement notifications

## 🌈 **Color Psychology for Wellness:**

### **Primary Colors:**
- **Teal (#4DB6AC)**: Calm, healing, balance, growth
- **Soft Blue (#64B5F6)**: Peace, trust, stability, water
- **Coral (#FF8A65)**: Warmth, energy, positivity, motivation

### **Mood Colors:**
- **Happy (#FFEB3B)**: Joy, optimism, energy
- **Sad (#2196F3)**: Support, comfort, understanding
- **Neutral (#9E9E9E)**: Balance, stability, calm
- **Angry (#F44336)**: Caution, attention, care

## 🔧 **Customization Options:**

### **1. Easy Color Changes:**
Edit `colors.xml` to change the main color scheme:
```xml
<color name="md_theme_light_primary">#YOUR_COLOR</color>
```

### **2. Add New Themes:**
Create new theme variants in `wellness_themes.xml`:
```xml
<style name="Theme.WellNest.YourTheme" parent="Theme.WellNest">
    <item name="colorPrimary">@color/your_primary</item>
    <!-- Add other customizations -->
</style>
```

### **3. Custom Typography:**
Modify `text_styles.xml` for different font styles:
```xml
<style name="TextAppearance.WellNest.Custom" parent="TextAppearance.WellNest.BodyLarge">
    <item name="android:fontFamily">@font/your_font</item>
    <item name="android:textSize">18sp</item>
</style>
```

## 📱 **Platform Considerations:**

### **Android Material 3:**
- Uses latest Material Design guidelines
- Supports dynamic color (Android 12+)
- Adaptive to system theme changes
- Proper contrast ratios for accessibility

### **Dark Mode Support:**
- Automatic switching based on system preference
- Proper color adaptation for dark backgrounds
- Reduced eye strain for evening use

## 🎯 **Recommendations:**

### **For Your WellNest App:**
1. **Keep the default theme** - It's perfectly designed for wellness
2. **Add mood-based switching** - Let users choose themes based on their mood
3. **Implement time-based themes** - Light during day, dark at night
4. **Consider seasonal themes** - Match user's environment and mood

### **Future Enhancements:**
1. **User customization** - Let users pick their favorite colors
2. **Mood-responsive themes** - Automatically adjust based on tracked mood
3. **Accessibility options** - High contrast, large text, reduced motion
4. **Seasonal updates** - Change themes based on time of year

## 🚀 **Next Steps:**

1. **Test the current theme** - Run your app and see how it looks
2. **Try different variants** - Test the mood and activity themes
3. **Add theme switching** - Implement user preference for themes
4. **Customize further** - Adjust colors or typography as needed

Your WellNest app now has a professional, wellness-optimized theme system that will provide users with a calming, supportive experience! 🌟






