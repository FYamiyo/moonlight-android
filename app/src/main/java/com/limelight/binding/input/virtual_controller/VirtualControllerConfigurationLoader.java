/**
 * Created by Karim Mreisi.
 */

package com.limelight.binding.input.virtual_controller;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.DisplayMetrics;

import com.limelight.nvstream.input.ControllerPacket;
import com.limelight.preferences.PreferenceConfiguration;

import org.json.JSONException;
import org.json.JSONObject;

public class VirtualControllerConfigurationLoader {
    public static final String OSC_PREFERENCE = "OSC";
    public static final String OSC_PORTRAIT_PREFERENCE = "OSC_PORTRAIT";

    private static int getPercent(
            int percent,
            int total) {
        return (int) (((float) total / (float) 100) * (float) percent);
    }

    // The default controls are specified using a grid of 128*72 cells at 16:9
    private static int screenScale(int units, int height) {
        return (int) (((float) height / (float) 72) * (float) units);
    }

    private static DigitalPad createDigitalPad(
            final VirtualController controller,
            final Context context) {

        DigitalPad digitalPad = new DigitalPad(controller, context);
        digitalPad.addDigitalPadListener(new DigitalPad.DigitalPadListener() {
            @Override
            public void onDirectionChange(int direction) {
                VirtualController.ControllerInputContext inputContext =
                        controller.getControllerInputContext();

                if ((direction & DigitalPad.DIGITAL_PAD_DIRECTION_LEFT) != 0) {
                    inputContext.inputMap |= ControllerPacket.LEFT_FLAG;
                }
                else {
                    inputContext.inputMap &= ~ControllerPacket.LEFT_FLAG;
                }
                if ((direction & DigitalPad.DIGITAL_PAD_DIRECTION_RIGHT) != 0) {
                    inputContext.inputMap |= ControllerPacket.RIGHT_FLAG;
                }
                else {
                    inputContext.inputMap &= ~ControllerPacket.RIGHT_FLAG;
                }
                if ((direction & DigitalPad.DIGITAL_PAD_DIRECTION_UP) != 0) {
                    inputContext.inputMap |= ControllerPacket.UP_FLAG;
                }
                else {
                    inputContext.inputMap &= ~ControllerPacket.UP_FLAG;
                }
                if ((direction & DigitalPad.DIGITAL_PAD_DIRECTION_DOWN) != 0) {
                    inputContext.inputMap |= ControllerPacket.DOWN_FLAG;
                }
                else {
                    inputContext.inputMap &= ~ControllerPacket.DOWN_FLAG;
                }

                controller.sendControllerInputContext();
            }
        });

        return digitalPad;
    }

    private static DigitalButton createDigitalButton(
            final int elementId,
            final int keyShort,
            final int keyLong,
            final int layer,
            final String text,
            final int icon,
            final VirtualController controller,
            final Context context) {
        DigitalButton button = new DigitalButton(controller, elementId, layer, context);
        button.setText(text);
        button.setIcon(icon);

        button.addDigitalButtonListener(new DigitalButton.DigitalButtonListener() {
            @Override
            public void onClick() {
                VirtualController.ControllerInputContext inputContext =
                        controller.getControllerInputContext();
                inputContext.inputMap |= keyShort;

                controller.sendControllerInputContext();
            }

            @Override
            public void onLongClick() {
                VirtualController.ControllerInputContext inputContext =
                        controller.getControllerInputContext();
                inputContext.inputMap |= keyLong;

                controller.sendControllerInputContext();
            }

            @Override
            public void onRelease() {
                VirtualController.ControllerInputContext inputContext =
                        controller.getControllerInputContext();
                inputContext.inputMap &= ~keyShort;
                inputContext.inputMap &= ~keyLong;

                controller.sendControllerInputContext();
            }
        });

        return button;
    }

    private static DigitalButton createLeftTrigger(
            final int layer,
            final String text,
            final int icon,
            final VirtualController controller,
            final Context context) {
        LeftTrigger button = new LeftTrigger(controller, layer, context);
        button.setText(text);
        button.setIcon(icon);
        return button;
    }

    private static DigitalButton createRightTrigger(
            final int layer,
            final String text,
            final int icon,
            final VirtualController controller,
            final Context context) {
        RightTrigger button = new RightTrigger(controller, layer, context);
        button.setText(text);
        button.setIcon(icon);
        return button;
    }

    private static AnalogStick createLeftStick(
            final VirtualController controller,
            final Context context) {
        return new LeftAnalogStick(controller, context);
    }

    private static AnalogStick createRightStick(
            final VirtualController controller,
            final Context context) {
        return new RightAnalogStick(controller, context);
    }


    private static final int TRIGGER_L_BASE_X = 1;
    private static final int TRIGGER_R_BASE_X = 92;
    private static final int TRIGGER_DISTANCE = 23;
    private static final int TRIGGER_BASE_Y = 31;
    private static final int TRIGGER_WIDTH = 12;
    private static final int TRIGGER_HEIGHT = 9;

    // Face buttons are defined based on the Y button (button number 9)
    private static final int BUTTON_BASE_X = 106;
    private static final int BUTTON_BASE_Y = 1;
    private static final int BUTTON_SIZE = 10;

    private static final int DPAD_BASE_X = 4;
    private static final int DPAD_BASE_Y = 41;
    private static final int DPAD_SIZE = 30;

    private static final int ANALOG_L_BASE_X = 6;
    private static final int ANALOG_L_BASE_Y = 4;
    private static final int ANALOG_R_BASE_X = 98;
    private static final int ANALOG_R_BASE_Y = 42;
    private static final int ANALOG_SIZE = 26;

    private static final int L3_R3_BASE_Y = 60;

    private static final int START_X = 83;
    private static final int BACK_X = 34;
    private static final int START_BACK_Y = 64;
    private static final int START_BACK_WIDTH = 12;
    private static final int START_BACK_HEIGHT = 7;

    // Make the Guide Menu be in the center of START and BACK menu
    private static final int GUIDE_X = START_X-BACK_X;
    private static final int GUIDE_Y = START_BACK_Y;

    private static final int PORTRAIT_GRID_WIDTH = 72;
    private static final int PORTRAIT_GRID_HEIGHT = 70;
    private static final int PORTRAIT_STICK_SIZE = 26;

    private static boolean isPortrait(DisplayMetrics screen) {
        return screen.heightPixels > screen.widthPixels;
    }

    private static String getPreferenceName(Context context) {
        return isPortrait(context.getResources().getDisplayMetrics()) ?
                OSC_PORTRAIT_PREFERENCE : OSC_PREFERENCE;
    }

    private static final class Layout {
        final int[] dpad = new int[4];
        final int[] a = new int[4];
        final int[] b = new int[4];
        final int[] x = new int[4];
        final int[] y = new int[4];
        final int[] lt = new int[4];
        final int[] rt = new int[4];
        final int[] lb = new int[4];
        final int[] rb = new int[4];
        final int[] leftStick = new int[4];
        final int[] rightStick = new int[4];
        final int[] back = new int[4];
        final int[] start = new int[4];
        final int[] guide = new int[4];
        final int[] l3 = new int[4];
        final int[] r3 = new int[4];

        private static void set(int[] rect, int left, int top, int width, int height) {
            rect[0] = left;
            rect[1] = top;
            rect[2] = width;
            rect[3] = height;
        }

        static Layout landscape(DisplayMetrics screen) {
            Layout l = new Layout();
            int height = screen.heightPixels;
            int rightDisplacement = screen.widthPixels - screen.heightPixels * 16 / 9;

            set(l.dpad, screenScale(DPAD_BASE_X, height), screenScale(DPAD_BASE_Y, height),
                    screenScale(DPAD_SIZE, height), screenScale(DPAD_SIZE, height));
            set(l.a, screenScale(BUTTON_BASE_X, height) + rightDisplacement,
                    screenScale(BUTTON_BASE_Y + 2 * BUTTON_SIZE, height),
                    screenScale(BUTTON_SIZE, height), screenScale(BUTTON_SIZE, height));
            set(l.b, screenScale(BUTTON_BASE_X + BUTTON_SIZE, height) + rightDisplacement,
                    screenScale(BUTTON_BASE_Y + BUTTON_SIZE, height),
                    screenScale(BUTTON_SIZE, height), screenScale(BUTTON_SIZE, height));
            set(l.x, screenScale(BUTTON_BASE_X - BUTTON_SIZE, height) + rightDisplacement,
                    screenScale(BUTTON_BASE_Y + BUTTON_SIZE, height),
                    screenScale(BUTTON_SIZE, height), screenScale(BUTTON_SIZE, height));
            set(l.y, screenScale(BUTTON_BASE_X, height) + rightDisplacement,
                    screenScale(BUTTON_BASE_Y, height),
                    screenScale(BUTTON_SIZE, height), screenScale(BUTTON_SIZE, height));
            set(l.lt, screenScale(TRIGGER_L_BASE_X, height), screenScale(TRIGGER_BASE_Y, height),
                    screenScale(TRIGGER_WIDTH, height), screenScale(TRIGGER_HEIGHT, height));
            set(l.rt, screenScale(TRIGGER_R_BASE_X + TRIGGER_DISTANCE, height) + rightDisplacement,
                    screenScale(TRIGGER_BASE_Y, height),
                    screenScale(TRIGGER_WIDTH, height), screenScale(TRIGGER_HEIGHT, height));
            set(l.lb, screenScale(TRIGGER_L_BASE_X + TRIGGER_DISTANCE, height),
                    screenScale(TRIGGER_BASE_Y, height),
                    screenScale(TRIGGER_WIDTH, height), screenScale(TRIGGER_HEIGHT, height));
            set(l.rb, screenScale(TRIGGER_R_BASE_X, height) + rightDisplacement,
                    screenScale(TRIGGER_BASE_Y, height),
                    screenScale(TRIGGER_WIDTH, height), screenScale(TRIGGER_HEIGHT, height));
            set(l.leftStick, screenScale(ANALOG_L_BASE_X, height), screenScale(ANALOG_L_BASE_Y, height),
                    screenScale(ANALOG_SIZE, height), screenScale(ANALOG_SIZE, height));
            set(l.rightStick, screenScale(ANALOG_R_BASE_X, height) + rightDisplacement,
                    screenScale(ANALOG_R_BASE_Y, height),
                    screenScale(ANALOG_SIZE, height), screenScale(ANALOG_SIZE, height));
            set(l.back, screenScale(BACK_X, height), screenScale(START_BACK_Y, height),
                    screenScale(START_BACK_WIDTH, height), screenScale(START_BACK_HEIGHT, height));
            set(l.start, screenScale(START_X, height) + rightDisplacement,
                    screenScale(START_BACK_Y, height),
                    screenScale(START_BACK_WIDTH, height), screenScale(START_BACK_HEIGHT, height));
            set(l.guide, screenScale(GUIDE_X, height) + rightDisplacement,
                    screenScale(GUIDE_Y, height),
                    screenScale(START_BACK_WIDTH, height), screenScale(START_BACK_HEIGHT, height));
            set(l.l3, screenScale(TRIGGER_L_BASE_X, height), screenScale(L3_R3_BASE_Y, height),
                    screenScale(TRIGGER_WIDTH, height), screenScale(TRIGGER_HEIGHT, height));
            set(l.r3, screenScale(TRIGGER_R_BASE_X + TRIGGER_DISTANCE, height) + rightDisplacement,
                    screenScale(L3_R3_BASE_Y, height),
                    screenScale(TRIGGER_WIDTH, height), screenScale(TRIGGER_HEIGHT, height));
            return l;
        }

        // Stacks the controls in a 72-unit-wide grid anchored to the bottom of the screen
        static Layout portrait(DisplayMetrics screen) {
            Layout l = new Layout();
            float unit = (float) screen.widthPixels / PORTRAIT_GRID_WIDTH;
            int originY = screen.heightPixels - (int) (unit * PORTRAIT_GRID_HEIGHT);
            int size = (int) (unit * BUTTON_SIZE);
            int stick = (int) (unit * PORTRAIT_STICK_SIZE);

            set(l.lt, (int) (unit * 1), originY, (int) (unit * TRIGGER_WIDTH), (int) (unit * TRIGGER_HEIGHT));
            set(l.lb, (int) (unit * 14), originY, (int) (unit * TRIGGER_WIDTH), (int) (unit * TRIGGER_HEIGHT));
            set(l.rb, (int) (unit * 46), originY, (int) (unit * TRIGGER_WIDTH), (int) (unit * TRIGGER_HEIGHT));
            set(l.rt, (int) (unit * 59), originY, (int) (unit * TRIGGER_WIDTH), (int) (unit * TRIGGER_HEIGHT));

            set(l.dpad, (int) (unit * 3), originY + (int) (unit * 11), (int) (unit * DPAD_SIZE), (int) (unit * DPAD_SIZE));
            set(l.y, (int) (unit * 51), originY + (int) (unit * 11), size, size);
            set(l.x, (int) (unit * 41), originY + (int) (unit * 21), size, size);
            set(l.b, (int) (unit * 61), originY + (int) (unit * 21), size, size);
            set(l.a, (int) (unit * 51), originY + (int) (unit * 31), size, size);

            set(l.leftStick, (int) (unit * 3), originY + (int) (unit * 44), stick, stick);
            set(l.rightStick, (int) (unit * 43), originY + (int) (unit * 44), stick, stick);

            int smallWidth = (int) (unit * START_BACK_WIDTH);
            int smallHeight = (int) (unit * START_BACK_HEIGHT);
            set(l.back, (int) (unit * 30), originY + (int) (unit * 44), smallWidth, smallHeight);
            set(l.guide, (int) (unit * 30), originY + (int) (unit * 54), smallWidth, smallHeight);
            set(l.start, (int) (unit * 30), originY + (int) (unit * 64), smallWidth, smallHeight);

            set(l.l3, l.lt[0], originY + (int) (unit * 11), l.lt[2], l.lt[3]);
            set(l.r3, l.rt[0], originY + (int) (unit * 11), l.rt[2], l.rt[3]);
            return l;
        }
    }

    private static void addElement(VirtualController controller, VirtualControllerElement element, int[] rect) {
        controller.addElement(element, rect[0], rect[1], rect[2], rect[3]);
    }

    public static void createDefaultLayout(final VirtualController controller, final Context context) {

        DisplayMetrics screen = context.getResources().getDisplayMetrics();
        PreferenceConfiguration config = PreferenceConfiguration.readPreferences(context);
        Layout layout = isPortrait(screen) ? Layout.portrait(screen) : Layout.landscape(screen);

        if (!config.onlyL3R3)
        {
            addElement(controller, createDigitalPad(controller, context), layout.dpad);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_A,
                    !config.flipFaceButtons ? ControllerPacket.A_FLAG : ControllerPacket.B_FLAG, 0, 1,
                    !config.flipFaceButtons ? "A" : "B", -1, controller, context), layout.a);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_B,
                    config.flipFaceButtons ? ControllerPacket.A_FLAG : ControllerPacket.B_FLAG, 0, 1,
                    config.flipFaceButtons ? "A" : "B", -1, controller, context), layout.b);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_X,
                    !config.flipFaceButtons ? ControllerPacket.X_FLAG : ControllerPacket.Y_FLAG, 0, 1,
                    !config.flipFaceButtons ? "X" : "Y", -1, controller, context), layout.x);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_Y,
                    config.flipFaceButtons ? ControllerPacket.X_FLAG : ControllerPacket.Y_FLAG, 0, 1,
                    config.flipFaceButtons ? "X" : "Y", -1, controller, context), layout.y);

            addElement(controller, createLeftTrigger(1, "LT", -1, controller, context), layout.lt);
            addElement(controller, createRightTrigger(1, "RT", -1, controller, context), layout.rt);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_LB,
                    ControllerPacket.LB_FLAG, 0, 1, "LB", -1, controller, context), layout.lb);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_RB,
                    ControllerPacket.RB_FLAG, 0, 1, "RB", -1, controller, context), layout.rb);

            addElement(controller, createLeftStick(controller, context), layout.leftStick);
            addElement(controller, createRightStick(controller, context), layout.rightStick);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_BACK,
                    ControllerPacket.BACK_FLAG, 0, 2, "BACK", -1, controller, context), layout.back);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_START,
                    ControllerPacket.PLAY_FLAG, 0, 3, "START", -1, controller, context), layout.start);
        }
        else {
            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_LSB,
                    ControllerPacket.LS_CLK_FLAG, 0, 1, "L3", -1, controller, context), layout.l3);

            addElement(controller, createDigitalButton(
                    VirtualControllerElement.EID_RSB,
                    ControllerPacket.RS_CLK_FLAG, 0, 1, "R3", -1, controller, context), layout.r3);
        }

        if(config.showGuideButton){
            addElement(controller, createDigitalButton(VirtualControllerElement.EID_GDB,
                    ControllerPacket.SPECIAL_BUTTON_FLAG, 0, 1, "GUIDE", -1, controller, context), layout.guide);
        }

        controller.setOpacity(config.oscOpacity);
    }

    public static void saveProfile(final VirtualController controller,
                                   final Context context) {
        SharedPreferences.Editor prefEditor = context.getSharedPreferences(getPreferenceName(context), Activity.MODE_PRIVATE).edit();

        for (VirtualControllerElement element : controller.getElements()) {
            String prefKey = ""+element.elementId;
            try {
                prefEditor.putString(prefKey, element.getConfiguration().toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        prefEditor.apply();
    }

    public static void loadFromPreferences(final VirtualController controller, final Context context) {
        SharedPreferences pref = context.getSharedPreferences(getPreferenceName(context), Activity.MODE_PRIVATE);

        for (VirtualControllerElement element : controller.getElements()) {
            String prefKey = ""+element.elementId;

            String jsonConfig = pref.getString(prefKey, null);
            if (jsonConfig != null) {
                try {
                    element.loadConfiguration(new JSONObject(jsonConfig));
                } catch (JSONException e) {
                    e.printStackTrace();

                    // Remove the corrupt element from the preferences
                    pref.edit().remove(prefKey).apply();
                }
            }
        }
    }
}
