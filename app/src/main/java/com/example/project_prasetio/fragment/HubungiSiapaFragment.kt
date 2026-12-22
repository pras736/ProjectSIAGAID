package com.example.project_prasetio.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.adapter.LayananDaruratAdapter
import com.example.project_prasetio.databinding.FragmentHubungiSiapaBinding
import com.example.project_prasetio.model.LayananDarurat
import com.example.project_prasetio.util.PhoneDialHelper

/**
 * HubungiSiapaFragment — ListView dengan Custom Adapter (BaseAdapter + ViewHolder):
 * - Memetakan jenis kejadian ke layanan darurat yang tepat
 * - Klik baris membuka papan telepon (ACTION_DIAL) dengan nomor layanan terisi
 */
class HubungiSiapaFragment : Fragment() {

    private var _binding: FragmentHubungiSiapaBinding? = null
    private val binding get() = _binding!!

    companion object {
        fun newInstance(): HubungiSiapaFragment = HubungiSiapaFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHubungiSiapaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavVisibility(false)

        binding.toolbarHubungiSiapa.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val layananList = listOf(
            LayananDarurat(
                "Kecelakaan atau sakit mendadak", "Ambulans Gawat Darurat",
                "Henti napas, pingsan, luka berat, kecelakaan lalu lintas", "119", R.drawable.ic_ambulance
            ),
            LayananDarurat(
                "Kebakaran", "Pemadam Kebakaran",
                "Api di rumah, gedung, kendaraan, atau lahan", "113", R.drawable.ic_fire
            ),
            LayananDarurat(
                "Kejahatan atau kekerasan", "Kepolisian RI",
                "Pencurian, perampokan, penganiayaan, kecelakaan dengan korban", "110", R.drawable.ic_police
            ),
            LayananDarurat(
                "Orang hilang, tenggelam, atau tertimbun", "BASARNAS (SAR)",
                "Pencarian dan pertolongan di darat, laut, dan pegunungan", "115", R.drawable.ic_basarnas
            ),
            LayananDarurat(
                "Bencana alam", "BNPB / BPBD",
                "Banjir, gempa bumi, longsor, dan erupsi gunung api", "117", R.drawable.ic_bpbd
            ),
            LayananDarurat(
                "Tidak yakin harus menelepon siapa", "Layanan Darurat Terpadu",
                "Satu nomor untuk semua jenis darurat, bebas pulsa 24 jam", "112", R.drawable.ic_emergency
            )
        )

        binding.listViewHubungiSiapa.adapter = LayananDaruratAdapter(layananList)
        binding.listViewHubungiSiapa.setOnItemClickListener { _, _, position, _ ->
            val layanan = layananList[position]
            PhoneDialHelper.openDialer(
                context = requireContext(),
                phoneNumber = layanan.nomor,
                toastMessage = "Membuka telepon: ${layanan.namaLayanan} (${layanan.nomor})"
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.setBottomNavVisibility(true)
        _binding = null
    }
}
