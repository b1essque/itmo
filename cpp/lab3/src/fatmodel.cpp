#include "fatmodel.h"

FatModel::FatModel(QObject *parent) : QAbstractItemModel(parent), m_rootNode(new TreeNode) {}

bool FatModel::readBootSector(QFile &file, BootSector &bs)
{
	if (!file.seek(0))
		return false;

	char buffer[512];
	qint64 bytesRead = file.read(buffer, sizeof(buffer));
	if (bytesRead != sizeof(buffer))
		return false;

	uchar byte1 = buffer[510];
	uchar byte2 = buffer[511];
	if (byte1 != FatConstants::BOOT_SIGNATURE_FIRST_BYTE || byte2 != FatConstants::BOOT_SIGNATURE_SECOND_BYTE)
		return false;

	memcpy(&bs, buffer, sizeof(BootSector));
	return true;
}

FatInfo FatModel::computeFatInfo(const BootSector &bs)
{
	FatInfo info;

	info.bytesPerSector = bs.bytesPerSector;
	info.sectorsPerCluster = bs.sectorsPerCluster;
	info.reservedSectors = bs.reservedSectors;
	info.numFATs = bs.numFATs;

	if (bs.fatSize16 != 0)
	{
		info.fatSize = bs.fatSize16;
		info.isFat32 = false;
	}
	else
	{
		info.fatSize = bs.fatSize32;
		info.isFat32 = true;
	}

	info.rootDirSectors = ((bs.rootEntries * 32) + (bs.bytesPerSector - 1)) / bs.bytesPerSector;
	info.rootCluster = bs.rootCluster;

	quint32 totalSectors = (bs.totalSectors16 != 0) ? bs.totalSectors16 : bs.totalSectors32;
	quint32 dataSectors = totalSectors - (bs.reservedSectors + bs.numFATs * info.fatSize + (info.isFat32 ? 0 : info.rootDirSectors));
	info.totalClusters = dataSectors / bs.sectorsPerCluster;

	info.dataStartSector = bs.reservedSectors + bs.numFATs * info.fatSize + (info.isFat32 ? 0 : info.rootDirSectors);

	return info;
}

bool FatModel::loadFromFile(const QString &path)
{
	if (m_file.isOpen())
		m_file.close();

	m_file.setFileName(path);
	if (!m_file.open(QIODevice::ReadOnly))
		return false;

	if (!readBootSector(m_file, m_bs))
	{
		m_file.close();
		return false;
	}

	m_info = computeFatInfo(m_bs);

	if (m_info.isFat12)
	{
		m_file.close();
		return false;
	}

	beginResetModel();
	delete m_rootNode;
	m_rootNode = new TreeNode;
	loadRootDirectory();
	endResetModel();

	return true;
}

void FatModel::loadRootDirectory()
{
	if (m_info.isFat32)
		readDirectoryCluster(m_info.rootCluster, m_rootNode);
	else
	{
		quint64 offset = quint64(m_info.reservedSectors + m_bs.numFATs * m_info.fatSize) * m_info.bytesPerSector;
		if (!m_file.seek(offset))
			return;
		quint32 size = m_info.rootDirSectors * m_info.bytesPerSector;

		QByteArray data = m_file.read(size);

		const DirectoryEntry *entries = reinterpret_cast< const DirectoryEntry * >(data.constData());
		int count = data.size() / sizeof(DirectoryEntry);

		processDirectoryEntries(entries, count, m_rootNode);
	}
}

quint8 FatModel::lfnChecksum(const quint8 *name) const
{
	quint8 sum = 0;
	for (int i = 0; i < 11; ++i)
		sum = ((sum >> 1) | ((sum & 1) << 7)) + name[i];
	return sum;
}

bool FatModel::isEndOfDirectory(const DirectoryEntry &e) const
{
	return e.name[0] == FatConstants::END_OF_DIRECTORY;
}

bool FatModel::isDeletedEntry(const DirectoryEntry &e) const
{
	return e.name[0] == FatConstants::DELETED_ENTRY;
}

bool FatModel::isLfnEntry(const DirectoryEntry &e) const
{
	return e.attributes == FatConstants::LFN_ATTRIBUTE;
}

bool FatModel::isDirectory(const DirectoryEntry &e) const
{
	return (e.attributes & FatConstants::DIRECTORY_ATTRIBUTE) != 0;
}

bool FatModel::isDotEntry(const DirectoryEntry &e) const
{
	return e.name[0] == FatConstants::DOT_ENTRY;
}

void FatModel::appendLfnChars(QString &str, const quint16 *chars, int count) const
{
	for (int i = 0; i < count; ++i)
	{
		const quint16 c = chars[i];
		if (c == FatConstants::LFN_END_MARKER || c == FatConstants::LFN_INVALID_CHAR)
			break;
		str += QChar(c);
	}
}

bool FatModel::isAnyParentDeleted(TreeNode *node) const
{
	TreeNode *parent = node->parent;
	while (parent != nullptr && parent != m_rootNode)
	{
		if (parent->isDeleted)
			return true;
		parent = parent->parent;
	}
	return false;
}

QString FatModel::buildLongName(const QVector< LfnDirectoryEntry > &lfnEntries) const
{
	QString longName;

	for (int j = lfnEntries.size() - 1; j >= 0; --j)
	{
		const LfnDirectoryEntry &lfnEntry = lfnEntries[j];
		appendLfnChars(longName, lfnEntry.name1, 5);
		appendLfnChars(longName, lfnEntry.name2, 6);
		appendLfnChars(longName, lfnEntry.name3, 2);
	}
	return longName.trimmed();
}

bool FatModel::isValidLfnChecksum(const QVector< LfnDirectoryEntry > &lfnEntries, const DirectoryEntry &e) const
{
	if (lfnEntries.isEmpty())
		return false;

	return lfnEntries.first().checksum == lfnChecksum(e.name);
}

QString FatModel::getOriginalFirstChar(const DirectoryEntry &entry, const QVector< LfnDirectoryEntry > &lfnEntries) const
{
	if (!lfnEntries.isEmpty())
	{
		QString longName = buildLongName(lfnEntries);
		if (!longName.isEmpty())
			return QString(longName[0]);
	}

	if (isDeletedEntry(entry))
	{
		quint8 originalFirstByte =
			entry.name[0] == FatConstants::DELETED_ENTRY ? FatConstants::SPECIAL_PREFIX_CHAR : entry.name[0];
		QByteArray firstCharBytes(1, originalFirstByte);
		QString decoded = QString::fromUtf8(firstCharBytes).at(0);
		return decoded.isEmpty() ? QString("?") : decoded;
	}

	QByteArray firstCharBytes(1, entry.name[0]);
	return QString::fromUtf8(firstCharBytes).at(0);
}

void FatModel::processDirectoryEntries(const DirectoryEntry *entries, int entriesCount, TreeNode *parentNode)
{
	QVector< LfnDirectoryEntry > lfnEntries;
	QTextCodec *codec = QTextCodec::codecForName("CP866");

	for (int i = 0; i < entriesCount; ++i)
	{
		const DirectoryEntry &entry = entries[i];

		if (isEndOfDirectory(entry))
			break;
		if (isLfnEntry(entry))
		{
			lfnEntries.append(*reinterpret_cast< const LfnDirectoryEntry * >(&entry));
			continue;
		}
		if (isDotEntry(entry))
		{
			lfnEntries.clear();
			continue;
		}

		TreeNode *node = new TreeNode;
		node->entry = entry;
		node->parent = parentNode;
		node->cluster = (entry.firstClusterHigh << 16) | entry.firstClusterLow;
		node->isDeleted = isDeletedEntry(entry);

		if (!lfnEntries.isEmpty() && (node->isDeleted || isValidLfnChecksum(lfnEntries, entry)))
			node->longName = buildLongName(lfnEntries);
		else
		{
			QString name8 = codec->toUnicode(QByteArray(reinterpret_cast< const char * >(entry.name), 8)).trimmed();
			QString ext = codec->toUnicode(QByteArray(reinterpret_cast< const char * >(entry.name + 8), 3)).trimmed();

			if (node->isDeleted && name8.startsWith(QChar(FatConstants::DELETED_ENTRY)))
			{
				QString firstChar = getOriginalFirstChar(entry, lfnEntries);
				if (name8.startsWith(QChar(FatConstants::DELETED_ENTRY)))
					name8[0] = firstChar[0];
			}
			node->longName = name8 + (!ext.isEmpty() ? "." + ext : "");
		}

		lfnEntries.clear();
		if (isDirectory(entry) && node->cluster != 0)
			readDirectoryCluster(node->cluster, node);
		parentNode->children.append(node);
	}
}

QByteArray FatModel::readClusters(quint32 startCluster, bool isDirectory)
{
	QByteArray data;
	quint32 cluster = startCluster;
	const quint32 bytesPerCluster = m_info.bytesPerSector * m_info.sectorsPerCluster;
	if (bytesPerCluster == 0)
		return data;

	while (cluster < (m_info.isFat32 ? FatConstants::FAT32_END_OF_CHAIN : FatConstants::FAT16_END_OF_CHAIN))
	{
		quint64 offset =
			quint64(m_info.dataStartSector + (cluster - FatConstants::FIRST_DATA_CLUSTER) * m_info.sectorsPerCluster) *
			m_info.bytesPerSector;
		if (!m_file.seek(offset))
			break;

		data.append(m_file.read(bytesPerCluster));
		cluster = getNextCluster(cluster);
	}

	if (!isDirectory)
		data.resize(data.size());

	return data;
}

void FatModel::readDirectoryCluster(quint32 cluster, TreeNode *parentNode)
{
	while (cluster < (m_info.isFat32 ? FatConstants::FAT32_END_OF_CHAIN : FatConstants::FAT16_END_OF_CHAIN))
	{
		QByteArray data = readClusters(cluster, true);
		int entriesCount = data.size() / sizeof(DirectoryEntry);
		const DirectoryEntry *entries = reinterpret_cast< const DirectoryEntry * >(data.constData());

		processDirectoryEntries(entries, entriesCount, parentNode);
		cluster = getNextCluster(cluster);
	}
}

quint32 FatModel::getNextCluster(quint32 cluster)
{
	quint64 fatOffset = quint64(m_info.reservedSectors) * m_info.bytesPerSector + quint64(cluster) * (m_info.isFat32 ? 4 : 2);

	if (!m_file.seek(fatOffset))
		return FatConstants::INVALID_CLUSTER;

	if (m_info.isFat32)
	{
		quint32 val;
		QByteArray buffer = m_file.read(4);
		if (buffer.size() != 4)
			return FatConstants::INVALID_CLUSTER;
		memcpy(&val, buffer.constData(), 4);
		return val;
	}
	else
	{
		quint16 val;
		QByteArray buffer = m_file.read(2);
		if (buffer.size() != 2)
			return FatConstants::INVALID_CLUSTER;
		memcpy(&val, buffer.constData(), 2);
		return val;
	}
}

TreeNode *FatModel::getNode(const QModelIndex &index) const
{
	if (index.isValid())
	{
		void *ptr = index.internalPointer();
		TreeNode *node = nullptr;
		memcpy(&node, &ptr, sizeof(ptr));
		return node;
	}
	return m_rootNode;
}

int FatModel::rowCount(const QModelIndex &parent) const
{
	return getNode(parent)->children.size();
}

int FatModel::columnCount(const QModelIndex &) const
{
	return 3;
}

QModelIndex FatModel::index(int row, int column, const QModelIndex &parent) const
{
	TreeNode *p = getNode(parent);
	if (row < 0 || row >= p->children.size() || column < 0 || column >= columnCount(QModelIndex()))
		return {};
	return createIndex(row, column, p->children[row]);
}

QVariant FatModel::headerData(int section, Qt::Orientation orientation, int role) const
{
	if (orientation == Qt::Horizontal && role == Qt::DisplayRole)
	{
		QStringList headers = { "Name", "Size", "Time" };

		if (section >= 0 && section < headers.size())
			return headers[section];
	}

	return {};
}

QModelIndex FatModel::parent(const QModelIndex &index) const
{
	if (!index.isValid())
		return {};
	TreeNode *node = getNode(index);
	TreeNode *p = node->parent;
	if (!p || p == m_rootNode)
		return {};
	TreeNode *gp = p->parent;
	int row = gp ? gp->children.indexOf(p) : 0;
	return createIndex(row, 0, p);
}

QVariant FatModel::data(const QModelIndex &index, int role) const
{
	if (!index.isValid())
		return {};

	TreeNode *node = getNode(index);
	const DirectoryEntry &e = node->entry;
	int col = index.column();

	if (role == Qt::DecorationRole && col == 0)
	{
		QStyle *style = QApplication::style();

		if (isDirectory(e))
			return style->standardIcon(QStyle::SP_DirIcon);
		else
			return style->standardIcon(QStyle::SP_FileIcon);
	}

	if (role != Qt::DisplayRole)
		return {};

	if (col == 0)
		return getName(node, e);
	else if (col == 1)
		return getSize(e);
	else if (col == 2)
		return getTime(e);

	return {};
}

QString FatModel::getName(TreeNode *node, const DirectoryEntry &e) const
{
	QTextCodec *codec = QTextCodec::codecForName("CP866");
	bool isDeleted = node->isDeleted || isAnyParentDeleted(node);

	if (!node->longName.isEmpty())
		return isDeleted ? ("[DELETED] " + node->longName) : node->longName;
	else
	{
		QByteArray raw(reinterpret_cast< const char * >(e.name), 11);
		QString name = codec->toUnicode(raw).trimmed();

		QString name8 = name.left(8).trimmed();
		QString ext = name.mid(8, 3).trimmed();
		if (!ext.isEmpty())
			name8 += "." + ext;

		if (!name8.isEmpty() && name8[0] == QChar(FatConstants::SPECIAL_PREFIX_CHAR))
			name8[0] = QChar(FatConstants::DELETED_ENTRY);

		return isDeleted ? ("[DELETED] " + name8) : name8;
	}
}

QString FatModel::getSize(const DirectoryEntry &e) const
{
	if (e.attributes & FatConstants::DIRECTORY_ATTRIBUTE)
		return "Dir";
	else
		return QLocale().toString(e.fileSize);
}

QVariant FatModel::getTime(const DirectoryEntry &e) const
{
	int hours = (e.writeTime >> FatConstants::TIME_HOUR_SHIFT) & FatConstants::TIME_HOUR_MASK;
	int minutes = (e.writeTime >> FatConstants::TIME_MINUTE_SHIFT) & FatConstants::TIME_MINUTE_MASK;
	int seconds = (e.writeTime & FatConstants::TIME_SECOND_MASK) * FatConstants::TIME_SECOND_MULTIPLIER;

	int year = FatConstants::BASE_YEAR + ((e.writeDate >> FatConstants::DATE_YEAR_SHIFT) & FatConstants::DATE_YEAR_MASK);
	int month = (e.writeDate >> FatConstants::DATE_MONTH_SHIFT) & FatConstants::DATE_MONTH_MASK;
	int day = e.writeDate & FatConstants::DATE_DAY_MASK;

	QDateTime dt(QDate(year, month, day), QTime(hours, minutes, seconds));
	return dt.toString("yyyy-MM-dd HH:mm:ss");
}

QByteArray FatModel::getFileData(const QModelIndex &index)
{
	TreeNode *node = getNode(index);
	if (!node || isDirectory(node->entry) || node->isDeleted)
		return QByteArray();

	return readClusters(node->cluster, false);
}

void FatModel::clear()
{
	beginResetModel();
	qDeleteAll(m_rootNode->children);
	m_rootNode->children.clear();
	endResetModel();
}
