package com.learning.platform.service.impl;

import com.learning.platform.mapper.PostMapper;
import com.learning.platform.model.Post;
import com.learning.platform.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Override
    public Post getById(Long id) {
        return postMapper.selectById(id);
    }

    @Override
    public List<Post> listPosts(Integer type, Long courseId, Long sectionId, Long groupId) {
        return postMapper.selectByCondition(type, courseId, sectionId, groupId);
    }

    @Override
    public Post createPost(Post post) {
        Date now = new Date();
        post.setCreateTime(now);
        post.setUpdateTime(now);
        if (post.getViewCount() == null) {
            post.setViewCount(0);
        }
        if (post.getCommentCount() == null) {
            post.setCommentCount(0);
        }
        if (post.getLikeCount() == null) {
            post.setLikeCount(0);
        }
        if (post.getStatus() == null) {
            post.setStatus(1);
        }
        postMapper.insert(post);
        return post;
    }
}
