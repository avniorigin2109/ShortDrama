package drama.shortseries.novelshort.moviesapp.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import drama.shortseries.novelshort.moviesapp.databinding.FragmentSettingBinding
import androidx.core.net.toUri

class SettingFragment : Fragment() {
    private var binding: FragmentSettingBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSettingBinding.inflate(inflater, container, false)

        binding?.layLanguage?.setOnClickListener {

        }

        binding?.subLanguage?.setOnClickListener {

        }

        binding?.layPolicy?.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, "https://www.google.com/".toUri())
            startActivity(intent)
        }

        binding?.layterms?.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, "https://www.google.com/".toUri())
            startActivity(intent)
        }

        return binding!!.getRoot()
    }
}