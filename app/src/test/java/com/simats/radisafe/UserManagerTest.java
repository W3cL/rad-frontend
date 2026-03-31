package com.simats.radisafe;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UserManagerTest {

    @Mock
    Context mockContext;
    @Mock
    Context mockAppContext;
    @Mock
    SharedPreferences mockPrefs;
    @Mock
    SharedPreferences.Editor mockEditor;

    private UserManager userManager;

    @Before
    public void setUp() {
        when(mockContext.getApplicationContext()).thenReturn(mockAppContext);
        when(mockAppContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        when(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor);
        when(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor);
        
        userManager = UserManager.getInstance(mockContext);
    }

    @Test
    public void testSetAndGetName() {
        String testName = "Manchi Pilla";
        userManager.setName(testName);
        verify(mockEditor).putString("user_name", testName);
        verify(mockEditor).apply();
    }

    @Test
    public void testGetInitials_SingleName() {
        when(mockPrefs.getString(eq("user_name"), anyString())).thenReturn("Manchi");
        assertEquals("M", userManager.getInitials());
    }

    @Test
    public void testGetInitials_MultipleNames() {
        when(mockPrefs.getString(eq("user_name"), anyString())).thenReturn("Manchi Pilla");
        assertEquals("MP", userManager.getInitials());
    }

    @Test
    public void testGetInitials_EmptyName() {
        when(mockPrefs.getString(eq("user_name"), anyString())).thenReturn("");
        assertEquals("DS", userManager.getInitials());
    }
}
