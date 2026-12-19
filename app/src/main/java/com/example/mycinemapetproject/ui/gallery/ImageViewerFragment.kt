package com.example.mycinemapetproject.ui.gallery


import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentImageViewerBinding
import androidx.core.graphics.drawable.toDrawable

class ImageViewerFragment : Fragment() {

    private var _binding: FragmentImageViewerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImageViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val urls = arguments?.getStringArray("urls")?.toList().orEmpty()
        val startIndex = arguments?.getInt("startIndex", 0) ?: 0

        if (urls.isEmpty()) {
            findNavController().navigateUp()
            return
        }

        hideSystemBars()

        binding.viewPager.adapter = ImagePagerAdapter(urls)
        binding.viewPager.setCurrentItem(startIndex.coerceIn(0, urls.lastIndex), false)

        updateIndicator(startIndex, urls.size)

        binding.viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    updateIndicator(position, urls.size)
                }
            }
        )

        binding.backButton.setOnClickListener { findNavController().navigateUp() }
    }

    private fun updateIndicator(position: Int, total: Int) {
        binding.pageIndicator.text = getString(
            R.string.image_viewer_indicator,
            position + 1,
            total
        )
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(
            requireActivity().window, binding.root
        )
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onDestroyView() {
        val controller = WindowInsetsControllerCompat(
            requireActivity().window, binding.root
        )
        controller.show(WindowInsetsCompat.Type.systemBars())
        super.onDestroyView()
        _binding = null
    }
}

class ImagePagerAdapter(
    private val urls: List<String>
) : RecyclerView.Adapter<ImagePagerAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val imageView = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.BLACK)
        }
        return VH(imageView)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        Glide.with(holder.itemView)
            .load(urls[position])
            .placeholder(Color.BLACK.toDrawable())
            .into(holder.itemView as ImageView)
    }

    override fun getItemCount(): Int = urls.size

    class VH(view: View) : RecyclerView.ViewHolder(view)
}