-- Одна операция Redis для удаления устаревших просмотров и изменения рейтинга.
local events, ranking = KEYS[1], KEYS[2]
local time = redis.call('TIME')
local now = time[1] * 1000 + math.floor(time[2] / 1000)
local window = 3600
local cutoff = now - window * 1000
local expired = redis.call('ZRANGEBYSCORE', events, '-inf', cutoff)
for _, event in ipairs(expired) do
    local member = string.match(event, '^([^|]+)|')
    redis.call('ZINCRBY', ranking, -1, member)
end
if #expired > 0 then
    redis.call('ZREMRANGEBYSCORE', events, '-inf', cutoff)
    redis.call('ZREMRANGEBYSCORE', ranking, '-inf', 0)
end

if ARGV[1] == 'view' then
    local member, uuid = ARGV[2], ARGV[3]
    redis.call('ZADD', events, now, member .. '|' .. uuid)
    redis.call('ZINCRBY', ranking, 1, member)
    redis.call('EXPIRE', events, window)
    redis.call('EXPIRE', ranking, window)
    return {}
end

return redis.call('ZREVRANGE', ranking, 0, 9, 'WITHSCORES')
