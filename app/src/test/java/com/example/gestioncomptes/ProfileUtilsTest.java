package com.example.gestioncomptes;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProfileUtilsTest {

    @Test
    public void buildsUppercaseInitialsFromFirstAndLastName() {
        assertEquals("TM", ProfileUtils.obtenirInitiales("taher", "mansour"));
        assertEquals("AM", ProfileUtils.obtenirInitiales("  alice ", " martin "));
    }

    @Test
    public void handlesSingleOrMissingNamesForInitials() {
        assertEquals("T", ProfileUtils.obtenirInitiales("Taher", ""));
        assertEquals("M", ProfileUtils.obtenirInitiales(null, "Mansour"));
        assertEquals("?", ProfileUtils.obtenirInitiales("   ", null));
    }

    @Test
    public void formatsFullNameCleanly() {
        assertEquals("Taher Mansour", ProfileUtils.formaterNomComplet(" Taher ", " Mansour "));
        assertEquals("Taher", ProfileUtils.formaterNomComplet("Taher", ""));
        assertEquals("Mansour", ProfileUtils.formaterNomComplet(null, "Mansour"));
        assertEquals("", ProfileUtils.formaterNomComplet(null, "  "));
    }

    @Test
    public void validatesMinimumPasswordLengthAndConfirmation() {
        assertFalse(ProfileUtils.estMotDePasseValide(null));
        assertFalse(ProfileUtils.estMotDePasseValide("1234567"));
        assertTrue(ProfileUtils.estMotDePasseValide("12345678"));

        assertTrue(ProfileUtils.motsDePasseIdentiques("secret123", "secret123"));
        assertFalse(ProfileUtils.motsDePasseIdentiques("secret123", "secret124"));
        assertFalse(ProfileUtils.motsDePasseIdentiques(null, "secret123"));
    }
}
