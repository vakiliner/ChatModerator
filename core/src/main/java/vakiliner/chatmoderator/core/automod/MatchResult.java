package vakiliner.chatmoderator.core.automod;

import static java.util.Objects.requireNonNull;

public class MatchResult {
	private final String keyword;
	private final String content;

	public MatchResult(String keyword, String content) {
		this.keyword = requireNonNull(keyword);
		this.content = requireNonNull(content);
	}

	public String getKeyword() {
		return this.keyword;
	}

	public String getContent() {
		return this.content;
	}
}
