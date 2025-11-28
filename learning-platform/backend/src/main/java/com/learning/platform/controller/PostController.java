package com.learning.platform.controller;

import com.learning.platform.model.Post;
import com.learning.platform.model.PostDto;
import com.learning.platform.model.User;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.PostService;
import com.learning.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    /**
     * 帖子详情（博客/讨论），公开可见
     */
    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable("id") Long id) {
        Post post = postService.getById(id);
        if (post == null) {
            return ResponseEntity.notFound().build();
        }
        PostDto dto = toDto(post);
        return ResponseEntity.ok(dto);
    }

    /**
     * 帖子列表：支持按类型、课程、小节过滤
     * type: 0-博客, 1-讨论, 2-问答
     */
    @GetMapping
    public ResponseEntity<List<PostDto>> listPosts(@RequestParam(value = "type", required = false) Integer type,
                                                   @RequestParam(value = "courseId", required = false) Long courseId,
                                                   @RequestParam(value = "sectionId", required = false) Long sectionId,
                                                   @RequestParam(value = "groupId", required = false) Long groupId) {
        List<Post> list = postService.listPosts(type, courseId, sectionId, groupId);
        List<PostDto> dtoList = list.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    /**
     * 创建帖子：需要登录（学生/老师/管理员皆可），前端根据场景设置 type/courseId/sectionId
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<PostDto> createPost(@AuthenticationPrincipal UserPrincipal currentUser,
                                              @RequestBody Post post) {
        post.setUserId(currentUser.getId());
        Post created = postService.createPost(post);
        PostDto dto = toDto(created);
        return ResponseEntity.ok(dto);
    }

    private PostDto toDto(Post post) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setUserId(post.getUserId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setType(post.getType());
        dto.setCourseId(post.getCourseId());
        dto.setSectionId(post.getSectionId());
        dto.setGroupId(post.getGroupId());
        dto.setViewCount(post.getViewCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setLikeCount(post.getLikeCount());
        dto.setCreateTime(post.getCreateTime());
        dto.setUpdateTime(post.getUpdateTime());
        dto.setStatus(post.getStatus());

        if (post.getUserId() != null) {
            User user = userService.getUserById(post.getUserId());
            if (user != null) {
                dto.setAuthorName(user.getUsername());
            }
        }
        return dto;
    }
}
