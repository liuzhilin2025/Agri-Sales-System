$p = 'd:\java_practice\AgriMall\agrimall-user\src\main\java\com\practice\agrimall\user\service\Impl\UserServiceImpl.java'
$c = [System.IO.File]::ReadAllText($p, [System.Text.Encoding]::UTF8)
$nl = if ($c.Contains("`r`n")) { "`r`n" } else { "`n" }

# Anchor: the getProfile builder's build line followed by method close and class close
$anchor = ('                .createTime(user.getCreateTime())' + $nl +
           '                .build();' + $nl +
           '    }' + $nl +
           '}')

$method = ('                .createTime(user.getCreateTime())' + $nl +
           '                .build();' + $nl +
           '    }' + $nl +
           $nl +
           '    @Override' + $nl +
           '    public void updateProfile(UpdateProfileReqDTO dto) {' + $nl +
           '        Long userId = StpUtil.getLoginIdAsLong();' + $nl +
           $nl +
           '        User update = new User();' + $nl +
           '        update.setId(userId);' + $nl +
           '        boolean changed = false;' + $nl +
           $nl +
           '        if (StringUtils.hasText(dto.getNickname())) {' + $nl +
           '            update.setNickname(dto.getNickname().trim());' + $nl +
           '            changed = true;' + $nl +
           '        }' + $nl +
           '        if (dto.getAvatar() != null) {' + $nl +
           '            update.setAvatar(dto.getAvatar());' + $nl +
           '            changed = true;' + $nl +
           '        }' + $nl +
           $nl +
           '        if (!changed) {' + $nl +
           '            return;' + $nl +
           '        }' + $nl +
           '        update.setUpdateTime(LocalDateTime.now());' + $nl +
           '        userMapper.updateById(update);' + $nl +
           '    }' + $nl +
           '}')

if (-not $c.Contains($anchor)) { throw 'anchor not found' }
$c = $c.Replace($anchor, $method)
[System.IO.File]::WriteAllText($p, $c, [System.Text.Encoding]::UTF8)
Write-Output 'patched OK'
