package com.example.mekanikgo.util

import com.example.mekanikgo.util.VehicleTypeMapper.Pilihan
import org.junit.Assert.assertEquals
import org.junit.Test

class VehicleTypeMapperTest {

    @Test
    fun motorDanMobilDimuatSebagaiKeduanya() {
        assertEquals(Pilihan.KEDUANYA, VehicleTypeMapper.fromStored("Motor & Mobil"))
    }

    @Test
    fun keduanyaLamaTetapDimuatSebagaiKeduanya() {
        assertEquals(Pilihan.KEDUANYA, VehicleTypeMapper.fromStored("Keduanya"))
    }

    @Test
    fun motorSajaDanMobilSajaDimuatBenar() {
        assertEquals(Pilihan.MOTOR, VehicleTypeMapper.fromStored("Motor"))
        assertEquals(Pilihan.MOBIL, VehicleTypeMapper.fromStored("Mobil"))
    }

    @Test
    fun hurufBesarKecilTidakBerpengaruh() {
        assertEquals(Pilihan.KEDUANYA, VehicleTypeMapper.fromStored("motor & mobil"))
        assertEquals(Pilihan.MOBIL, VehicleTypeMapper.fromStored("MOBIL"))
    }

    @Test
    fun nilaiKosongAtauNullKembaliKeMotor() {
        assertEquals(Pilihan.MOTOR, VehicleTypeMapper.fromStored(null))
        assertEquals(Pilihan.MOTOR, VehicleTypeMapper.fromStored(""))
    }

    @Test
    fun simpanLaluMuatMenghasilkanPilihanYangSama() {
        for (pilihan in Pilihan.values()) {
            val tersimpan = VehicleTypeMapper.toStored(pilihan)
            assertEquals(pilihan, VehicleTypeMapper.fromStored(tersimpan))
        }
    }
}