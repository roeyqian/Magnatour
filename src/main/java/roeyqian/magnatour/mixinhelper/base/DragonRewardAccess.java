/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.mixinhelper.base;

/** Access to the server-side reward snapshot owned by each dragon. */
public interface DragonRewardAccess {

  boolean magnatour$hasUniverseReward();

}
