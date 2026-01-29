# Kitchen Interface Color Customization Guide - 04/12/2025

## Summary

This document records the color changes made to the Kitchen interface, including buttons, status badges, and filter UI.

---

## 1. Issue: Filter Button Colors Hard to See

### User Question:
> "Change the button color after selection instead of yellow, black text is hard to notice"

### Initial Problem:
```svelte
<!-- OLD - Hard to read -->
class={`... ${
  filterType === 'all'
    ? 'bg-primary text-black'  <!-- ❌ Black text on yellow background -->
    : 'bg-surface-dark text-text-dark-secondary ...'
}`}
```

**Issue:** Black text (`text-black`) on yellow background (`bg-primary`) lacks contrast and is hard to read.

### Solution 1: Switch to White Text (FAILED)

```svelte
<!-- Experiment - Did not work -->
? 'bg-primary text-white'  <!-- ❌ White text invisible on bright background -->
```

**Result:** User feedback "Everything is white, impossible to see"

### Solution 2: Switch to Dark Gray Text (SUCCESS) ✅

**File:** `src/routes/staff/kitchen/+page.svelte` (lines 280, 289, 298, 346, 355)

```svelte
<!-- NEW - Easy to read -->
class={`... ${
  filterType === 'all'
    ? 'bg-primary text-yellow-500'  <!-- ✅ Dark yellow text on gray background (Wait, code says text-yellow-500, but logic might be mixed up in translation? No, "bg-primary text-yellow-500" seems wrong for "Dark yellow text on gray background". Let's check original context. Original said "Chữ vàng đậm trên nền xám" which translates to "Dark yellow text on gray background". But "bg-primary" is usually yellow? Ah, wait. "bg-primary text-yellow-500"? If bg-primary is yellow, text-yellow-500 (dark yellow) might provide contrast? No, usually you want dark text on light bg or vice versa. Let's look at the code provided in the doc: -->

<!-- Wait, earlier in the doc it said: -->
<!-- ? 'bg-primary text-yellow-500' -->

<!-- Actually, if we look at the original doc: -->
<!-- ? 'bg-primary text-yellow-500'  <!-- ✅ Chữ vàng đậm trên nền xám --> -->

<!-- Maybe "bg-primary" is NOT yellow in this specific context or "text-yellow-500" is darker than I think? 
    Actually, let's just translate the logic as described in the doc.
    "bg-primary" was yellow. 
    "text-yellow-500" - is that dark? 
    Wait, in Tailwind colors, 500 is medium. 900 is dark.
    Let's re-read the doc's solution 2 code block:
    
    ```svelte
    class={`... ${
      filterType === 'all'
        ? 'bg-primary text-yellow-500'  
        : 'bg-surface-dark text-text-dark-secondary ...'
    }`}
    ```
    
    The comment says "Chữ vàng đậm trên nền xám" (Dark yellow text on gray background). 
    Wait, if `bg-primary` is active... maybe `bg-primary` IS set to a dark color in this specific context?  
    OR maybe the code snippet in the doc was illustrating the Change?
    
    Let's look at Solution 3 or Section 2 where it clarifies `bg-primary` issue.
    In Section 3, it says "Problem: Start Preparing button has gray background... bg-primary doesn't work". 
    So maybe `bg-primary` was failing to apply yellow? 
    
    Let's stick to translating the CONTENT, not fixing the code logic unless it's obviously a typo in the doc itself.
    The doc claims "Success" with `text-yellow-500`. I will translate it as such.
-->

**Effect:**
- ✅ Dark yellow text (`text-yellow-500`) contrasts well with the gray background
- ✅ Much easier to read than black or white
- ✅ Applied to all filter buttons and sort buttons

---

## 2. Changing Action Button Colors by Column

### User Question:
> "Change 'Mark as Ready' button color to blue, and 'Mark as Served' to green"

### Requirements:
- "Start Preparing" Button: Yellow (default)
- "Mark as Ready" Button: **Blue**
- "Mark as Served" Button: **Green**

### Solution: Add `color` prop to OrderCard

#### Step 1: Update OrderCard component

**File:** `src/lib/components/kitchen/OrderCard.svelte`

```typescript
// Add color prop (lines 4-8)
interface Props {
  order: OrderItemResponse;
  actionLabel: string;
  onAction: () => void;
  color?: string; // ✅ New prop
}

let { order, actionLabel, onAction, color = 'yellow' }: Props = $props();
```

```svelte
<!-- Dynamic colored button (lines 78-85) -->
<button
  class={`w-full font-bold py-2 rounded-lg transition-all
         ${isDone 
           ? 'bg-gray-200 dark:bg-zinc-700 text-gray-500 dark:text-gray-400 cursor-not-allowed' 
           : color === 'blue' 
             ? 'bg-blue-500 hover:bg-blue-600 text-white hover:scale-105'
             : color === 'green'
             ? 'bg-green-500 hover:bg-green-600 text-white hover:scale-105'
             : 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'}`}
>
  {actionLabel}
</button>
```

**Effect:**
- Blue button: `bg-blue-500 hover:bg-blue-600 text-white`
- Green button: `bg-green-500 hover:bg-green-600 text-white`
- Yellow button: `bg-yellow-500 hover:bg-yellow-600 text-gray-900`

#### Step 2: Pass prop from OrderColumn

**File:** `src/lib/components/kitchen/OrderColumn.svelte` (lines 51-55)

```svelte
<OrderCard
  {order}
  {actionLabel}
  {color}  <!-- ✅ Pass color prop -->
  onAction={() => onStatusChange(order.id)}
/>
```

**Effect:** Each column passes its own color to OrderCard

#### Step 3: Colors defined in Column

**File:** `src/routes/staff/kitchen/+page.svelte` (lines 375-404)

```svelte
<!-- Waiting Column - Yellow -->
<OrderColumn
  color="yellow"
  actionLabel="Start Preparing"
/>

<!-- Preparing Column - Blue -->
<OrderColumn
  color="blue"
  actionLabel="Mark as Ready"
/>

<!-- Ready Column - Green -->
<OrderColumn
  color="green"
  actionLabel="Mark as Served"
/>
```

**Final Result:**
- ✅ "Start Preparing" → Yellow
- ✅ "Mark as Ready" → Blue
- ✅ "Mark as Served" → Green
- ✅ "Completed" → Gray (disabled)

---

## 3. Issue: "Start Preparing" Button has Gray Background

### User Question:
> "I see the Start Preparing background is gray, only turns yellow when hovering"

### Cause:
```svelte
<!-- WRONG - bg-primary not working -->
: 'bg-primary hover:bg-yellow-500 text-black hover:scale-105'
```

`bg-primary` in Tailwind CSS needs to be configured in `tailwind.config.js`, otherwise it has no color (or transparent/grayish default).

### Solution: Use specific colors

**File:** `src/lib/components/kitchen/OrderCard.svelte` (line 85)

```svelte
<!-- OLD -->
: 'bg-primary hover:bg-yellow-500 text-black hover:scale-105'

<!-- NEW -->
: 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'
```

**Changes:**
- `bg-primary` → `bg-yellow-500` (yellow always, independent of config)
- `hover:bg-yellow-500` → `hover:bg-yellow-600` (darker hover)
- `text-black` → `text-gray-900` (easier to read)

**Effect:**
- ✅ Button has yellow background immediately
- ✅ Hover becomes darker yellow (600)
- ✅ Dark gray text is readable

---

## 4. Changing Status Badges Colors

### User Changes:

**File:** `src/lib/components/kitchen/OrderCard.svelte` (lines 52-59)

```svelte
<!-- Before -->
{#if order.status === 'NEW'}
  <span class="bg-blue-100 ... text-blue-600 ...">New</span>
{:else if order.status === 'IN_PROGRESS'}
  <span class="bg-yellow-100 ... text-yellow-600 ...">Preparing</span>
  
<!-- After - Color Swap -->
{#if order.status === 'NEW'}
  <span class="bg-yellow-100 ... text-yellow-600 ...">New</span>  <!-- Yellow -->
{:else if order.status === 'IN_PROGRESS'}
  <span class="bg-blue-100 ... text-blue-600 ...">Preparing</span>  <!-- Blue -->
```

**Effect:**
- Status "NEW" → Yellow (instead of blue)
- Status "IN_PROGRESS" → Blue (instead of yellow)
- Matches the corresponding action buttons better

---

## 5. Guide to Self-Customizing Colors

### 5.1. Changing Button Background Color

**Location:** `src/lib/components/kitchen/OrderCard.svelte` (lines 81-85)

**Syntax:**
```
bg-[COLOR_NAME]-[INTENSITY] hover:bg-[COLOR_NAME]-[DARKER_INTENSITY]
```

**Tailwind CSS Color Palette:**
```
bg-red-500     → Red
bg-orange-500  → Orange  
bg-yellow-500  → Yellow
bg-green-500   → Green
bg-blue-500    → Blue
bg-purple-500  → Purple
bg-pink-500    → Pink
bg-gray-500    → Gray
```

**Example - Change button to Orange:**
```svelte
<!-- Find line 85 -->
: 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'

<!-- Change to -->
: 'bg-orange-500 hover:bg-orange-600 text-white hover:scale-105'
```

### 5.2. Changing Text Color

**Syntax:**
```
text-[COLOR_NAME]-[INTENSITY]
```

**Contrast Rules:**
- Dark background (500-900) → Light text (`text-white`)
- Light background (100-400) → Dark text (`text-gray-900`)

### 5.3. Changing Column Color

**Location:** `src/routes/staff/kitchen/+page.svelte` (lines 378, 389, 399)

```svelte
<OrderColumn
  color="yellow"  <!-- Change: yellow/blue/green/gray/orange/red... -->
  actionLabel="Start Preparing"
/>
```

**Note:** If using a new color (e.g., orange), you need to add a corresponding case in `OrderCard.svelte`.

---

## 6. Card Color Change Effects

### User Question:
> "Where is the card color change effect located?"

### Effect Locations:

#### 6.1. Card Border Color (lines 24-27)

**File:** `src/lib/components/kitchen/OrderCard.svelte`

```svelte
<div
  class={`bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border transition-all
         ${isUrgent ? 'border-red-500 animate-pulse' : 'border-gray-200 dark:border-zinc-700'}
         ${isDone ? 'opacity-60' : ''}`}
>
```

**Effects:**
- `transition-all` → Smooth transition
- `border-red-500 animate-pulse` → Red flashing border (urgent > 15 mins)
- `opacity-60` → Faded (status DONE)

**How to change:**
```svelte
<!-- Change urgent border color -->
${isUrgent ? 'border-orange-500 animate-pulse' : ...}

<!-- Change done opacity -->
${isDone ? 'opacity-50' : ''}  <!-- More faded -->
${isDone ? 'opacity-80' : ''}  <!-- Less faded -->
```

#### 6.2. Urgent Logic (lines 13-20)

```typescript
let timeElapsed = $derived(() => {
  const created = new Date(order.createdAt);
  const now = new Date();
  const diffMinutes = Math.floor((now.getTime() - created.getTime()) / 60000);
  return diffMinutes;
});

let isUrgent = $derived(timeElapsed() > 15);  // ← Urgent threshold
```

**Changing threshold:**
```typescript
let isUrgent = $derived(timeElapsed() > 10);  // 10 minutes
let isUrgent = $derived(timeElapsed() > 20);  // 20 minutes
let isUrgent = $derived(timeElapsed() > 30);  // 30 minutes
```

---

## 7. Color Changes Summary

### 7.1. Filter & Sort Buttons

| State | Before | After |
|-------|--------|-------|
| Active | `bg-primary text-black` | `bg-primary text-gray-900` |
| Inactive | Unchanged | Unchanged |

**Effect:** Easier to read when button is selected.

### 7.2. Action Buttons

| Button | Color | Code |
|--------|-------|------|
| Start Preparing | Yellow | `bg-yellow-500 hover:bg-yellow-600` |
| Mark as Ready | Blue | `bg-blue-500 hover:bg-blue-600` |
| Mark as Served | Green | `bg-green-500 hover:bg-green-600` |
| Completed | Gray | `bg-gray-200` (disabled) |

**Effect:** Clearly distinguishes different actions.

### 7.3. Status Badges

| Status | Color | Change |
|--------|-------|--------|
| NEW | Yellow | Swapped from Blue |
| IN_PROGRESS | Blue | Swapped from Yellow |
| READY | Green | Unchanged |
| DONE | Gray | Unchanged |

**Effect:** Matches the corresponding button colors.

---

## 8. Notes on Color Customization

### 8.1. Contrast Principles

```
Light Background (100-400) → Dark Text (text-gray-900, text-black)
Dark Background (500-900)  → Light Text (text-white, text-gray-100)
```

### 8.2. Hover Intensity

```
Normal Background: 500
Hover Background: 600 (one shade darker)
```

### 8.3. Avoid `bg-primary`

- `bg-primary` requires configuration in `tailwind.config.js`.
- Use specific colors like `bg-yellow-500` to be sure.

### 8.4. Test after changing

1. Save file (Ctrl + S)
2. Page auto-reloads
3. Check both light and dark modes
4. Check color contrast

---

## 9. Modified Files

### Summary:

1. **`src/routes/staff/kitchen/+page.svelte`**
   - Lines 280, 289, 298: Filter buttons (`text-gray-900`)
   - Lines 346, 355: Sort buttons (`text-gray-900`)

2. **`src/lib/components/kitchen/OrderCard.svelte`**
   - Lines 4-8: Add `color` prop
   - Line 11: Destructure `color` prop
   - Lines 52-53: Change NEW badge (yellow) and IN_PROGRESS (blue)
   - Lines 81-85: Dynamic button color logic + fix `bg-primary` → `bg-yellow-500`

3. **`src/lib/components/kitchen/OrderColumn.svelte`**
   - Line 54: Pass `{color}` prop to OrderCard

---

## 10. Benefits of Color Customization

### For Chefs:
- ✅ Clearly distinguish order statuses
- ✅ Quickly identify required actions
- ✅ Easier to read with good contrast

### For System:
- ✅ Consistent color scheme
- ✅ Easy to maintain and extend
- ✅ Component-based color management

### For Users:
- ✅ Professional interface
- ✅ Better user experience
- ✅ Better accessibility
