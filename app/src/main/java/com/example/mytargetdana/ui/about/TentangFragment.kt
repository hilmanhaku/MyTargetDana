package com.example.mytargetdana.ui.about

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mytargetdana.R
import com.example.mytargetdana.databinding.FragmentTentangBinding

class TentangFragment : Fragment() {

    private var _binding: FragmentTentangBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTentangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val devList = listOf(
            DeveloperItem("Albazzi Abdillah", "2523276", R.drawable.albazziabdillah2523276),
            DeveloperItem("Izka Syahida Zahra", "2524109", R.drawable.izkasyahidazahra2524109),
            DeveloperItem("Adryan Nazwan Pratama", "2524112", R.drawable.adryannazwanpratama2524112),
            DeveloperItem("Hilman Hadi Kusuma", "2524123", R.drawable.hilmanhadikusuma_2524123),
            DeveloperItem("Rissa Annisa", "2524135", R.drawable.rissaannisa2524135)
        )

        binding.rvDevelopers.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = DeveloperAdapter(devList)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
