package com.example.smartstock

import com.example.smartstock.domain.license.CloudLicenseManager
import org.junit.Assert.*
import org.junit.Test

class CloudLicenseManagerTest {

    @Test
    fun testGenerateAndValidateCodeFormat() {
        val code1 = CloudLicenseManager.generateCode(1)
        assertTrue(code1.startsWith("STK-0001-"))
        assertTrue(code1.endsWith("243"))

        val parsedIndex1 = CloudLicenseManager.validateCodeFormat(code1)
        assertEquals(1, parsedIndex1)

        val code5000 = CloudLicenseManager.generateCode(5000)
        assertTrue(code5000.startsWith("STK-5000-"))
        val parsedIndex5000 = CloudLicenseManager.validateCodeFormat(code5000)
        assertEquals(5000, parsedIndex5000)
    }

    @Test
    fun testInvalidCodeFormat() {
        assertNull(CloudLicenseManager.validateCodeFormat("INVALID-CODE"))
        assertNull(CloudLicenseManager.validateCodeFormat("STK-0000-A243"))
        assertNull(CloudLicenseManager.validateCodeFormat("STK-5001-A243"))
        assertNull(CloudLicenseManager.validateCodeFormat("STK-0001-Z243")) // wrong checksum char
    }
}
