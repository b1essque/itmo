#ifndef FATMODELH_H
#define FATMODELH_H

#include <QAbstractItemModel>
#include <QApplication>
#include <QDataStream>
#include <QDateTime>
#include <QDebug>
#include <QFile>
#include <QStyle>
#include <QTextCodec>
#include <QVector>

namespace FatConstants
{
	constexpr quint8 BOOT_SIGNATURE_FIRST_BYTE = 0x55;
	constexpr quint8 BOOT_SIGNATURE_SECOND_BYTE = 0xAA;

	constexpr quint8 END_OF_DIRECTORY = 0x00;
	constexpr quint8 DELETED_ENTRY = 0xE5;
	constexpr quint8 DOT_ENTRY = '.';
	constexpr quint8 SPECIAL_PREFIX_CHAR = 0x05;

	constexpr quint8 LFN_ATTRIBUTE = 0x0F;
	constexpr quint8 DIRECTORY_ATTRIBUTE = 0x10;

	constexpr quint16 LFN_END_MARKER = 0x0000;
	constexpr quint16 LFN_INVALID_CHAR = 0xFFFF;
	constexpr quint16 FAT16_END_OF_CHAIN = 0xFFF8u;

	constexpr quint32 FAT32_END_OF_CHAIN = 0x0FFFFFF8u;
	constexpr quint32 FIRST_DATA_CLUSTER = 2;
	constexpr quint32 INVALID_CLUSTER = 0xFFFFFFFFu;

	constexpr int TIME_HOUR_SHIFT = 11;
	constexpr quint16 TIME_HOUR_MASK = 0x1F;
	constexpr int TIME_MINUTE_SHIFT = 5;
	constexpr quint16 TIME_MINUTE_MASK = 0x3F;
	constexpr quint16 TIME_SECOND_MASK = 0x1F;
	constexpr int TIME_SECOND_MULTIPLIER = 2;

	constexpr int DATE_YEAR_SHIFT = 9;
	constexpr quint16 DATE_YEAR_MASK = 0x7F;
	constexpr int BASE_YEAR = 1980;
	constexpr int DATE_MONTH_SHIFT = 5;
	constexpr quint16 DATE_MONTH_MASK = 0x0F;
	constexpr quint16 DATE_DAY_MASK = 0x1F;
}	 // namespace FatConstants

#pragma pack(push, 1)
struct BootSector
{
	quint8 jmpCode[3];
	quint8 oemName[8];
	quint16 bytesPerSector;
	quint8 sectorsPerCluster;
	quint16 reservedSectors;
	quint8 numFATs;
	quint16 rootEntries;
	quint16 totalSectors16;
	quint8 mediaDescriptor;
	quint16 fatSize16;
	quint16 sectorsPerTrack;
	quint16 numHeads;
	quint32 hiddenSectors;
	quint32 totalSectors32;

	quint32 fatSize32;
	quint16 flags;
	quint16 fatVersion;
	quint32 rootCluster;
	quint16 fsInfoSector;
	quint16 backupBootSector;
	quint8 reserved[12];
	quint8 driveNumber;
	quint8 ntFlags;
	quint8 signature;
	quint32 volumeID;
	quint8 volumeLabel[11];
	quint8 fsType[8];
	quint8 bootCode[420];
	quint16 bootSignature;
};
#pragma pack(pop)

struct FatInfo
{
	bool isFat12 = false;
	bool isFat32;
	quint8 numFATs;
	quint32 bytesPerSector;
	quint32 sectorsPerCluster;
	quint32 reservedSectors;
	quint32 fatSize;
	quint32 rootDirSectors;
	quint32 rootCluster;
	quint32 dataStartSector;
	quint32 totalClusters;
};

#pragma pack(push, 1)
struct DirectoryEntry
{
	quint8 name[11];
	quint8 attributes;
	quint8 reserved;
	quint8 creationTimeMs;
	quint16 creationTime;
	quint16 creationDate;
	quint16 accessDate;
	quint16 firstClusterHigh;
	quint16 writeTime;
	quint16 writeDate;
	quint16 firstClusterLow;
	quint32 fileSize;
};
#pragma pack(pop)

#pragma pack(push, 1)
struct LfnDirectoryEntry
{
	quint8 sequenceNumber;
	quint16 name1[5];
	quint8 attributes;
	quint8 reserved;
	quint8 checksum;
	quint16 name2[6];
	quint16 zero;
	quint16 name3[2];
};
#pragma pack(pop)

struct TreeNode
{
	~TreeNode() { qDeleteAll(children); }
	DirectoryEntry entry;
	QString longName;
	QVector< TreeNode* > children;
	TreeNode* parent = nullptr;
	uint32_t cluster = 0;
	bool isDeleted = false;
};

class FatModel : public QAbstractItemModel
{
	Q_OBJECT

  public:
	explicit FatModel(QObject* parent = nullptr);
	~FatModel()
	{
		if (m_file.isOpen())
			m_file.close();
		delete m_rootNode;
	}

	bool loadFromFile(const QString& path);
	QByteArray getFileData(const QModelIndex& index);
	void clear();

	QVariant data(const QModelIndex& index, int role) const override;
	QModelIndex index(int row, int column, const QModelIndex& parent) const override;

  private:
	QTextCodec* m_oemCodec = nullptr;
	QFile m_file;
	BootSector m_bs{};
	FatInfo m_info{};
	TreeNode* m_rootNode = nullptr;

	bool readBootSector(QFile& file, BootSector& bs);
	FatInfo computeFatInfo(const BootSector& bs);
	void loadRootDirectory();
	quint32 getNextCluster(quint32 cluster);
	TreeNode* getNode(const QModelIndex& index) const;
	quint8 lfnChecksum(const quint8* name) const;
	void processDirectoryEntries(const DirectoryEntry* entries, int entriesCount, TreeNode* parentNode);
	void readDirectoryCluster(quint32 cluster, TreeNode* parentNode);
	QByteArray readClusters(quint32 startCluster, bool isDirectory);

	QModelIndex parent(const QModelIndex& index) const override;
	int rowCount(const QModelIndex& parent) const override;
	int columnCount(const QModelIndex& parent) const override;
	QVariant headerData(int section, Qt::Orientation orientation, int role) const override;

	bool isEndOfDirectory(const DirectoryEntry& e) const;
	bool isDeletedEntry(const DirectoryEntry& e) const;
	bool isLfnEntry(const DirectoryEntry& e) const;
	bool isDirectory(const DirectoryEntry& e) const;
	bool isDotEntry(const DirectoryEntry& e) const;

	void appendLfnChars(QString& str, const quint16* chars, int count) const;
	QString buildLongName(const QVector< LfnDirectoryEntry >& lfnEntries) const;
	bool isValidLfnChecksum(const QVector< LfnDirectoryEntry >& lfnEntries, const DirectoryEntry& e) const;
	QString getOriginalFirstChar(const DirectoryEntry& entry, const QVector< LfnDirectoryEntry >& lfnEntries) const;

	QString getName(TreeNode* node, const DirectoryEntry& e) const;
	QString getSize(const DirectoryEntry& e) const;
	QVariant getTime(const DirectoryEntry& e) const;
	bool isAnyParentDeleted(TreeNode* node) const;
};

#endif	  // FATMODELH_H
